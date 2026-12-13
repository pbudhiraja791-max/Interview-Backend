package com.interviewhub.dao;

import com.interviewhub.database.DBConnection;
import com.interviewhub.model.SubjectPerformance;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SkillAnalysis DAO
 * Manages persistent CRUD operations for the 'skill_analysis' table using JDBC PreparedStatement
 * and atomic transactions so Skill Gap Analysis results are permanently stored in MySQL.
 */
public class SkillAnalysisDAO {

    /**
     * Inserts or updates all analyzed skill/subject metrics for a candidate atomically.
     */
    public void saveOrUpdateCandidateAnalysis(int candidateId, List<SubjectPerformance> subjects) throws SQLException {
        if (subjects == null || subjects.isEmpty()) {
            return;
        }

        String upsertSql = "INSERT INTO skill_analysis " +
                "(candidate_id, skill_name, average_score, first_score, latest_score, attempt_count, trend_delta, proficiency_level, data_source, recommendation_text) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "average_score = VALUES(average_score), " +
                "first_score = VALUES(first_score), " +
                "latest_score = VALUES(latest_score), " +
                "attempt_count = VALUES(attempt_count), " +
                "trend_delta = VALUES(trend_delta), " +
                "proficiency_level = VALUES(proficiency_level), " +
                "data_source = VALUES(data_source), " +
                "recommendation_text = VALUES(recommendation_text), " +
                "last_analyzed_at = CURRENT_TIMESTAMP";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(upsertSql)) {
                for (SubjectPerformance sp : subjects) {
                    stmt.setInt(1, candidateId);
                    stmt.setString(2, sp.getSubjectName());
                    stmt.setDouble(3, sp.getAverageScore());
                    stmt.setDouble(4, sp.getFirstScore());
                    stmt.setDouble(5, sp.getLatestScore());
                    stmt.setInt(6, sp.getAttemptCount());
                    stmt.setDouble(7, sp.getTrendDelta());
                    stmt.setString(8, sp.getProficiencyLevel());
                    stmt.setString(9, sp.getDataSource() != null ? sp.getDataSource() : "Live");
                    stmt.setString(10, buildRecommendationNote(sp));
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            conn.commit();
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

    /**
     * Reads all persisted skill_analysis records for a candidate, ordered weakest-first.
     */
    public List<SubjectPerformance> getSkillAnalysisByCandidate(int candidateId) throws SQLException {
        List<SubjectPerformance> list = new ArrayList<>();
        String sql = "SELECT * FROM skill_analysis WHERE candidate_id = ? ORDER BY average_score ASC, skill_name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, candidateId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new SubjectPerformance(
                            rs.getString("skill_name"),
                            rs.getDouble("average_score"),
                            rs.getDouble("first_score"),
                            rs.getDouble("latest_score"),
                            rs.getInt("attempt_count"),
                            rs.getDouble("trend_delta"),
                            rs.getString("proficiency_level"),
                            rs.getString("data_source")
                    ));
                }
            }
        }
        return list;
    }

    /**
     * Deletes a specific persisted skill analysis row for a candidate.
     */
    public boolean deleteSkillAnalysis(int candidateId, String skillName) throws SQLException {
        String sql = "DELETE FROM skill_analysis WHERE candidate_id = ? AND skill_name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, candidateId);
            stmt.setString(2, skillName);
            return stmt.executeUpdate() > 0;
        }
    }

    private String buildRecommendationNote(SubjectPerformance sp) {
        if ("WEAK".equalsIgnoreCase(sp.getProficiencyLevel())) {
            return String.format("PRIORITY FOCUS [%s - %.1f%%]: Practice fundamentals and mock interviews.",
                    sp.getSubjectName(), sp.getAverageScore());
        }
        if ("MODERATE".equalsIgnoreCase(sp.getProficiencyLevel())) {
            return String.format("DEVELOPING [%s - %.1f%%]: Attempt intermediate problems to reach >= 75%%.",
                    sp.getSubjectName(), sp.getAverageScore());
        }
        return String.format("STRONG [%s - %.1f%%]: Maintain mastery with advanced/HARD practice.",
                sp.getSubjectName(), sp.getAverageScore());
    }
}
