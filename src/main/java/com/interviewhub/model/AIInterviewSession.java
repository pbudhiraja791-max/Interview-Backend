package com.interviewhub.model;

import com.interviewhub.interfaces.Evaluatable;



import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * AIInterviewSession Model (implements Evaluatable)
 * Represents a full AI-conducted interview tailored to a candidate's target job role and skills.
 */
public class AIInterviewSession implements Evaluatable {

    private int sessionId;
    private int candidateId;
    private String candidateName;
    private String jobRole;
    private String targetSkills;
    private String difficulty;
    private int totalQuestions;
    private Double overallScore;
    private String strengthsSummary;
    private String weaknessesSummary;
    private String detailedFeedback;
    private String evaluationMode; // LOCAL_AI, EXTERNAL_AI
    private String status;         // IN_PROGRESS, COMPLETED
    private Timestamp startedAt;
    private Timestamp completedAt;
    private List<AIInterviewAnswer> answers = new ArrayList<>();

    public AIInterviewSession() {
    }

    public AIInterviewSession(int sessionId, int candidateId, String jobRole, String targetSkills,
                              String difficulty, int totalQuestions, Double overallScore,
                              String strengthsSummary, String weaknessesSummary, String detailedFeedback,
                              String evaluationMode, String status, Timestamp startedAt, Timestamp completedAt) {
        this.sessionId = sessionId;
        this.candidateId = candidateId;
        this.jobRole = jobRole;
        this.targetSkills = targetSkills;
        this.difficulty = difficulty;
        this.totalQuestions = totalQuestions;
        this.overallScore = overallScore;
        this.strengthsSummary = strengthsSummary;
        this.weaknessesSummary = weaknessesSummary;
        this.detailedFeedback = detailedFeedback;
        this.evaluationMode = evaluationMode;
        this.status = status;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(int candidateId) {
        this.candidateId = candidateId;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public String getTargetSkills() {
        return targetSkills;
    }

    public void setTargetSkills(String targetSkills) {
        this.targetSkills = targetSkills;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    @Override
    public Double getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(Double overallScore) {
        this.overallScore = overallScore;
    }

    public String getStrengthsSummary() {
        return strengthsSummary;
    }

    public void setStrengthsSummary(String strengthsSummary) {
        this.strengthsSummary = strengthsSummary;
    }

    public String getWeaknessesSummary() {
        return weaknessesSummary;
    }

    public void setWeaknessesSummary(String weaknessesSummary) {
        this.weaknessesSummary = weaknessesSummary;
    }

    public String getDetailedFeedback() {
        return detailedFeedback;
    }

    public void setDetailedFeedback(String detailedFeedback) {
        this.detailedFeedback = detailedFeedback;
    }

    public String getEvaluationMode() {
        return evaluationMode;
    }

    public void setEvaluationMode(String evaluationMode) {
        this.evaluationMode = evaluationMode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Timestamp startedAt) {
        this.startedAt = startedAt;
    }

    public Timestamp getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Timestamp completedAt) {
        this.completedAt = completedAt;
    }

    public List<AIInterviewAnswer> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AIInterviewAnswer> answers) {
        this.answers = answers != null ? answers : new ArrayList<>();
    }

    @Override
    public boolean isEvaluated() {
        return "COMPLETED".equalsIgnoreCase(status) && overallScore != null;
    }

    @Override
    public String generateEvaluationSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================================\n");
        sb.append(String.format("  AI INTERVIEW EVALUATION REPORT (Session #%d)%n", sessionId));
        sb.append("==================================================================\n");
        if (candidateName != null) {
            sb.append(String.format("Candidate       : %s (ID: %d)%n", candidateName, candidateId));
        }
        sb.append(String.format("Target Job Role : %s%n", jobRole));
        sb.append(String.format("Skills Tested   : %s%n", targetSkills));
        sb.append(String.format("Difficulty      : %s | Engine: %s%n", difficulty, evaluationMode));
        sb.append(String.format("Overall Score   : %s%n",
                overallScore != null ? String.format("%.2f / 100.00", overallScore) : "Pending"));
        if (completedAt != null) {
            sb.append(String.format("Completed At    : %s%n", completedAt));
        }
        sb.append("------------------------------------------------------------------\n");
        sb.append("Strengths Identified:\n  ").append(strengthsSummary != null ? strengthsSummary : "N/A").append("\n");
        sb.append("Areas to Improve (Weaknesses):\n  ").append(weaknessesSummary != null ? weaknessesSummary : "N/A").append("\n");
        sb.append("AI Detailed Feedback:\n  ").append(detailedFeedback != null ? detailedFeedback : "N/A").append("\n");

        if (answers != null && !answers.isEmpty()) {
            sb.append("------------------------------------------------------------------\n");
            sb.append("Question-by-Question AI Assessment:\n");
            int idx = 1;
            for (AIInterviewAnswer ans : answers) {
                sb.append(String.format("  Q%d [%s] %s%n", idx++, ans.getSkillTag(),
                        ans.getQuestionText() != null ? ans.getQuestionText() : "Question #" + ans.getQuestionId()));
                sb.append(String.format("     Your Answer : %s%n", ans.getCandidateAnswer()));
                sb.append(String.format("     AI Score    : %.2f / 100.00%n", ans.getScoreAwarded()));
                sb.append(String.format("     Strength    : %s%n", ans.getStrengthPoint()));
                sb.append(String.format("     Weakness    : %s%n", ans.getWeaknessPoint()));
                sb.append(String.format("     Feedback    : %s%n", ans.getAiFeedback()));
            }
        }
        sb.append("==================================================================\n");
        return sb.toString();
    }
}
