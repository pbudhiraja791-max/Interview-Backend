package com.interviewhub.dao;

import com.interviewhub.database.DBConnection;
import com.interviewhub.model.Question;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Question DAO
 * Manages full CRUD operations for Technical and HR interview questions.
 */
public class QuestionDAO {

    public int createQuestion(Question question) throws SQLException {
        String sql = "INSERT INTO questions (question_text, category, difficulty, specialization, subject, job_role, expected_keywords, sample_answer, created_by) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, question.getQuestionText());
            stmt.setString(2, question.getCategory());
            stmt.setString(3, question.getDifficulty() != null ? question.getDifficulty() : "MEDIUM");
            stmt.setString(4, question.getSpecialization());
            stmt.setString(5, question.getSubject() != null && !question.getSubject().trim().isEmpty()
                    ? question.getSubject().trim() : "General");
            stmt.setString(6, question.getJobRole() != null && !question.getJobRole().trim().isEmpty()
                    ? question.getJobRole().trim() : "Software Engineer");
            if (question.getExpectedKeywords() != null && !question.getExpectedKeywords().trim().isEmpty()) {
                stmt.setString(7, question.getExpectedKeywords().trim());
            } else {
                stmt.setNull(7, Types.VARCHAR);
            }
            if (question.getSampleAnswer() != null && !question.getSampleAnswer().trim().isEmpty()) {
                stmt.setString(8, question.getSampleAnswer().trim());
            } else {
                stmt.setNull(8, Types.VARCHAR);
            }
            if (question.getCreatedBy() != null) {
                stmt.setInt(9, question.getCreatedBy());
            } else {
                stmt.setNull(9, Types.INTEGER);
            }

            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    question.setQuestionId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Failed to create question, no ID generated.");
    }

    public Question getQuestionById(int questionId) throws SQLException {
        String sql = "SELECT * FROM questions WHERE question_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractQuestion(rs);
                }
            }
        }
        return null;
    }

    public List<Question> getAllQuestions() throws SQLException {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT * FROM questions ORDER BY question_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(extractQuestion(rs));
            }
        }
        return list;
    }

    public List<Question> getQuestionsByCategory(String category) throws SQLException {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE category = ? ORDER BY question_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, category.toUpperCase());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(extractQuestion(rs));
                }
            }
        }
        return list;
    }

    public List<String> getAvailableSubjects() throws SQLException {
        List<String> subjects = new ArrayList<>();
        String sql = "SELECT DISTINCT subject FROM questions WHERE subject IS NOT NULL AND TRIM(subject) <> '' ORDER BY subject ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                subjects.add(rs.getString("subject"));
            }
        }
        return subjects;
    }

    public List<Question> getQuestionsBySubject(String subject, String difficulty) throws SQLException {
        List<Question> list = new ArrayList<>();
        boolean filterDiff = difficulty != null && !difficulty.trim().isEmpty() && !"ALL".equalsIgnoreCase(difficulty.trim());
        String sql = filterDiff
                ? "SELECT * FROM questions WHERE LOWER(subject) = LOWER(?) AND difficulty = ? ORDER BY question_id ASC"
                : "SELECT * FROM questions WHERE LOWER(subject) = LOWER(?) ORDER BY question_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, subject.trim());
            if (filterDiff) {
                stmt.setString(2, difficulty.trim().toUpperCase());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(extractQuestion(rs));
                }
            }
        }
        return list;
    }

    public List<String> getAvailableJobRoles() throws SQLException {
        List<String> roles = new ArrayList<>();
        String sql = "SELECT DISTINCT job_role FROM questions WHERE job_role IS NOT NULL AND TRIM(job_role) <> '' AND job_role <> 'All Roles' ORDER BY job_role ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                roles.add(rs.getString("job_role"));
            }
        }
        return roles;
    }

    public boolean updateQuestion(Question question) throws SQLException {
        String sql = "UPDATE questions SET question_text = ?, category = ?, difficulty = ?, specialization = ?, subject = ?, job_role = ?, expected_keywords = ?, sample_answer = ? WHERE question_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, question.getQuestionText());
            stmt.setString(2, question.getCategory());
            stmt.setString(3, question.getDifficulty());
            stmt.setString(4, question.getSpecialization());
            stmt.setString(5, question.getSubject() != null ? question.getSubject() : "General");
            stmt.setString(6, question.getJobRole() != null ? question.getJobRole() : "Software Engineer");
            stmt.setString(7, question.getExpectedKeywords());
            stmt.setString(8, question.getSampleAnswer());
            stmt.setInt(9, question.getQuestionId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteQuestion(int questionId) throws SQLException {
        String sql = "DELETE FROM questions WHERE question_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, questionId);
            return stmt.executeUpdate() > 0;
        }
    }

    private Question extractQuestion(ResultSet rs) throws SQLException {
        int createdByVal = rs.getInt("created_by");
        Integer createdBy = rs.wasNull() ? null : createdByVal;

        return new Question(
                rs.getInt("question_id"),
                rs.getString("question_text"),
                rs.getString("category"),
                rs.getString("difficulty"),
                rs.getString("specialization"),
                rs.getString("subject"),
                rs.getString("job_role"),
                rs.getString("expected_keywords"),
                rs.getString("sample_answer"),
                createdBy
        );
    }
}
