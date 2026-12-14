package com.interviewhub.dao;

import com.interviewhub.database.DBConnection;
import com.interviewhub.model.AIInterviewAnswer;
import com.interviewhub.model.AIInterviewSession;


import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AIInterview DAO
 * Handles JDBC PreparedStatement persistence and atomic transactions
 * for 'ai_interview_sessions' and 'ai_interview_answers'.
 */
public class AIInterviewDAO {

    /**
     * Saves a completed AI Interview session and all evaluated answers in a single ACID transaction.
     */
    public int saveCompletedSessionTransaction(AIInterviewSession session, List<AIInterviewAnswer> answers)
            throws SQLException {
        String insertSessionSql = "INSERT INTO ai_interview_sessions " +
                "(candidate_id, job_role, target_skills, difficulty, total_questions, overall_score, " +
                "strengths_summary, weaknesses_summary, detailed_feedback, evaluation_mode, status, completed_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'COMPLETED', CURRENT_TIMESTAMP)";

        String insertAnswerSql = "INSERT INTO ai_interview_answers " +
                "(session_id, question_id, skill_tag, candidate_answer, score_awarded, ai_feedback, strength_point, weakness_point) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int sessionId;
            try (PreparedStatement sStmt = conn.prepareStatement(insertSessionSql, Statement.RETURN_GENERATED_KEYS)) {
                sStmt.setInt(1, session.getCandidateId());
                sStmt.setString(2, session.getJobRole());
                sStmt.setString(3, session.getTargetSkills());
                sStmt.setString(4, session.getDifficulty() != null ? session.getDifficulty() : "MEDIUM");
                sStmt.setInt(5, session.getTotalQuestions());
                sStmt.setDouble(6, session.getOverallScore() != null ? session.getOverallScore() : 0.0);
                sStmt.setString(7, session.getStrengthsSummary());
                sStmt.setString(8, session.getWeaknessesSummary());
                sStmt.setString(9, session.getDetailedFeedback());
                sStmt.setString(10, session.getEvaluationMode() != null ? session.getEvaluationMode() : "LOCAL_AI");

                if (sStmt.executeUpdate() == 0) {
                    throw new SQLException("Creating AI interview session failed, no rows affected.");
                }

                try (ResultSet keys = sStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        sessionId = keys.getInt(1);
                        session.setSessionId(sessionId);
                    } else {
                        throw new SQLException("Creating AI interview session failed, no ID generated.");
                    }
                }
            }

            if (answers != null && !answers.isEmpty()) {
                try (PreparedStatement aStmt = conn.prepareStatement(insertAnswerSql)) {
                    for (AIInterviewAnswer ans : answers) {
                        ans.setSessionId(sessionId);
                        aStmt.setInt(1, sessionId);
                        aStmt.setInt(2, ans.getQuestionId());
                        aStmt.setString(3, ans.getSkillTag());
                        aStmt.setString(4, ans.getCandidateAnswer());
                        aStmt.setDouble(5, ans.getScoreAwarded());
                        aStmt.setString(6, ans.getAiFeedback());
                        aStmt.setString(7, ans.getStrengthPoint());
                        aStmt.setString(8, ans.getWeaknessPoint());
                        aStmt.addBatch();
                    }
                    aStmt.executeBatch();
                }
            }

            conn.commit();
            return sessionId;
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

    public List<AIInterviewSession> getSessionsByCandidate(int candidateId) throws SQLException {
        List<AIInterviewSession> list = new ArrayList<>();
        String sql = "SELECT s.*, u.name AS candidate_name " +
                "FROM ai_interview_sessions s " +
                "JOIN candidates c ON s.candidate_id = c.candidate_id " +
                "JOIN users u ON c.user_id = u.user_id " +
                "WHERE s.candidate_id = ? " +
                "ORDER BY s.started_at DESC, s.session_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, candidateId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(extractSession(rs));
                }
            }
        }
        return list;
    }

    public List<AIInterviewSession> getAllSessions() throws SQLException {
        List<AIInterviewSession> list = new ArrayList<>();
        String sql = "SELECT s.*, u.name AS candidate_name " +
                "FROM ai_interview_sessions s " +
                "JOIN candidates c ON s.candidate_id = c.candidate_id " +
                "JOIN users u ON c.user_id = u.user_id " +
                "ORDER BY s.started_at DESC, s.session_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(extractSession(rs));
            }
        }
        return list;
    }

    public AIInterviewSession getSessionById(int sessionId) throws SQLException {
        String sql = "SELECT s.*, u.name AS candidate_name " +
                "FROM ai_interview_sessions s " +
                "JOIN candidates c ON s.candidate_id = c.candidate_id " +
                "JOIN users u ON c.user_id = u.user_id " +
                "WHERE s.session_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sessionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    AIInterviewSession session = extractSession(rs);
                    session.setAnswers(getAnswersBySessionId(sessionId));
                    return session;
                }
            }
        }
        return null;
    }

    public List<AIInterviewAnswer> getAnswersBySessionId(int sessionId) throws SQLException {
        List<AIInterviewAnswer> answers = new ArrayList<>();
        String sql = "SELECT a.*, q.question_text " +
                "FROM ai_interview_answers a " +
                "JOIN questions q ON a.question_id = q.question_id " +
                "WHERE a.session_id = ? " +
                "ORDER BY a.answer_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sessionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    AIInterviewAnswer ans = new AIInterviewAnswer();
                    ans.setAnswerId(rs.getInt("answer_id"));
                    ans.setSessionId(rs.getInt("session_id"));
                    ans.setQuestionId(rs.getInt("question_id"));
                    ans.setQuestionText(rs.getString("question_text"));
                    ans.setSkillTag(rs.getString("skill_tag"));
                    ans.setCandidateAnswer(rs.getString("candidate_answer"));
                    ans.setScoreAwarded(rs.getDouble("score_awarded"));
                    ans.setAiFeedback(rs.getString("ai_feedback"));
                    ans.setStrengthPoint(rs.getString("strength_point"));
                    ans.setWeaknessPoint(rs.getString("weakness_point"));
                    ans.setAnsweredAt(rs.getTimestamp("answered_at"));
                    answers.add(ans);
                }
            }
        }
        return answers;
    }

    /**
     * Retrieves chronological per-skill scores from AI interview sessions for Skill Gap Analysis.
     */
    public Map<String, List<Double>> getSkillScoresTrendByCandidate(int candidateId) throws SQLException {
        Map<String, List<Double>> trendMap = new LinkedHashMap<>();
        String sql = "SELECT a.skill_tag, a.score_awarded " +
                "FROM ai_interview_answers a " +
                "JOIN ai_interview_sessions s ON a.session_id = s.session_id " +
                "WHERE s.candidate_id = ? AND s.status = 'COMPLETED' " +
                "ORDER BY s.started_at ASC, a.answer_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, candidateId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String skill = rs.getString("skill_tag");
                    double score = rs.getDouble("score_awarded");
                    trendMap.computeIfAbsent(skill, k -> new ArrayList<>()).add(score);
                }
            }
        }
        return trendMap;
    }

    private AIInterviewSession extractSession(ResultSet rs) throws SQLException {
        double scoreVal = rs.getDouble("overall_score");
        Double overallScore = rs.wasNull() ? null : scoreVal;

        AIInterviewSession session = new AIInterviewSession(
                rs.getInt("session_id"),
                rs.getInt("candidate_id"),
                rs.getString("job_role"),
                rs.getString("target_skills"),
                rs.getString("difficulty"),
                rs.getInt("total_questions"),
                overallScore,
                rs.getString("strengths_summary"),
                rs.getString("weaknesses_summary"),
                rs.getString("detailed_feedback"),
                rs.getString("evaluation_mode"),
                rs.getString("status"),
                rs.getTimestamp("started_at"),
                rs.getTimestamp("completed_at")
        );
        session.setCandidateName(rs.getString("candidate_name"));
        return session;
    }
}
