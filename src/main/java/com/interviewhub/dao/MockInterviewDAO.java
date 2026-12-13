package com.interviewhub.dao;

import com.interviewhub.database.DBConnection;
import com.interviewhub.model.MockInterview;
import com.interviewhub.model.MockInterviewAnswer;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * MockInterview DAO
 * Handles JDBC persistence for independent mock interview sessions and per-question answers.
 */
public class MockInterviewDAO {

    /**
     * Persists a completed mock interview session and all question responses atomically.
     */
    public int saveCompletedMockInterviewTransaction(MockInterview session, List<MockInterviewAnswer> answers)
            throws SQLException {
        String insertSessionSql = "INSERT INTO mock_interviews " +
                "(candidate_id, subject, difficulty, total_questions, overall_score, status, completed_at) " +
                "VALUES (?, ?, ?, ?, ?, 'COMPLETED', CURRENT_TIMESTAMP)";
        String insertAnswerSql = "INSERT INTO mock_interview_answers " +
                "(mock_interview_id, question_id, candidate_answer, score_awarded, evaluation_notes) " +
                "VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int mockId;
            try (PreparedStatement sStmt = conn.prepareStatement(insertSessionSql, Statement.RETURN_GENERATED_KEYS)) {
                sStmt.setInt(1, session.getCandidateId());
                sStmt.setString(2, session.getSubject());
                sStmt.setString(3, session.getDifficulty() != null ? session.getDifficulty() : "ALL");
                sStmt.setInt(4, session.getTotalQuestions());
                if (session.getOverallScore() != null) {
                    sStmt.setDouble(5, session.getOverallScore());
                } else {
                    sStmt.setDouble(5, 0.0);
                }

                if (sStmt.executeUpdate() == 0) {
                    throw new SQLException("Creating mock interview session failed, no rows affected.");
                }

                try (ResultSet keys = sStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        mockId = keys.getInt(1);
                        session.setMockInterviewId(mockId);
                    } else {
                        throw new SQLException("Creating mock interview session failed, no ID generated.");
                    }
                }
            }

            if (answers != null && !answers.isEmpty()) {
                try (PreparedStatement aStmt = conn.prepareStatement(insertAnswerSql)) {
                    for (MockInterviewAnswer ans : answers) {
                        ans.setMockInterviewId(mockId);
                        aStmt.setInt(1, mockId);
                        aStmt.setInt(2, ans.getQuestionId());
                        aStmt.setString(3, ans.getCandidateAnswer());
                        aStmt.setDouble(4, ans.getScoreAwarded());
                        aStmt.setString(5, ans.getEvaluationNotes());
                        aStmt.addBatch();
                    }
                    aStmt.executeBatch();
                }
            }

            conn.commit();
            return mockId;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    public List<MockInterview> getMockInterviewsByCandidate(int candidateId) throws SQLException {
        List<MockInterview> list = new ArrayList<>();
        String sql = "SELECT m.*, u.name AS candidate_name " +
                "FROM mock_interviews m " +
                "JOIN candidates c ON m.candidate_id = c.candidate_id " +
                "JOIN users u ON c.user_id = u.user_id " +
                "WHERE m.candidate_id = ? " +
                "ORDER BY m.started_at DESC, m.mock_interview_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, candidateId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(extractMockInterview(rs));
                }
            }
        }
        return list;
    }

    public MockInterview getMockInterviewById(int mockInterviewId) throws SQLException {
        String sql = "SELECT m.*, u.name AS candidate_name " +
                "FROM mock_interviews m " +
                "JOIN candidates c ON m.candidate_id = c.candidate_id " +
                "JOIN users u ON c.user_id = u.user_id " +
                "WHERE m.mock_interview_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mockInterviewId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    MockInterview session = extractMockInterview(rs);
                    session.setAnswers(getAnswersByMockInterviewId(mockInterviewId));
                    return session;
                }
            }
        }
        return null;
    }

    public List<MockInterviewAnswer> getAnswersByMockInterviewId(int mockInterviewId) throws SQLException {
        List<MockInterviewAnswer> answers = new ArrayList<>();
        String sql = "SELECT a.*, q.question_text, q.difficulty, q.sample_answer " +
                "FROM mock_interview_answers a " +
                "JOIN questions q ON a.question_id = q.question_id " +
                "WHERE a.mock_interview_id = ? " +
                "ORDER BY a.answer_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mockInterviewId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    MockInterviewAnswer ans = new MockInterviewAnswer();
                    ans.setAnswerId(rs.getInt("answer_id"));
                    ans.setMockInterviewId(rs.getInt("mock_interview_id"));
                    ans.setQuestionId(rs.getInt("question_id"));
                    ans.setQuestionText(rs.getString("question_text"));
                    ans.setDifficulty(rs.getString("difficulty"));
                    ans.setSampleAnswer(rs.getString("sample_answer"));
                    ans.setCandidateAnswer(rs.getString("candidate_answer"));
                    ans.setScoreAwarded(rs.getDouble("score_awarded"));
                    ans.setEvaluationNotes(rs.getString("evaluation_notes"));
                    ans.setAnsweredAt(rs.getTimestamp("answered_at"));
                    answers.add(ans);
                }
            }
        }
        return answers;
    }

    /**
     * Retrieves chronological scores per subject from completed mock interviews for Skill Gap Analysis.
     */
    public Map<String, List<Double>> getChronologicalSubjectScores(int candidateId) throws SQLException {
        Map<String, List<Double>> subjectScores = new LinkedHashMap<>();
        String sql = "SELECT subject, overall_score FROM mock_interviews " +
                "WHERE candidate_id = ? AND status = 'COMPLETED' AND overall_score IS NOT NULL " +
                "ORDER BY started_at ASC, mock_interview_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, candidateId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String subject = rs.getString("subject");
                    double score = rs.getDouble("overall_score");
                    subjectScores.computeIfAbsent(subject, k -> new ArrayList<>()).add(score);
                }
            }
        }
        return subjectScores;
    }

    private MockInterview extractMockInterview(ResultSet rs) throws SQLException {
        double scoreVal = rs.getDouble("overall_score");
        Double overallScore = rs.wasNull() ? null : scoreVal;

        MockInterview mock = new MockInterview(
                rs.getInt("mock_interview_id"),
                rs.getInt("candidate_id"),
                rs.getString("subject"),
                rs.getString("difficulty"),
                rs.getInt("total_questions"),
                overallScore,
                rs.getString("status"),
                rs.getTimestamp("started_at"),
                rs.getTimestamp("completed_at")
        );
        mock.setCandidateName(rs.getString("candidate_name"));
        return mock;
    }
}
