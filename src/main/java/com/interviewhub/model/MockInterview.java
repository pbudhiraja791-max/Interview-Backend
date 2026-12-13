package com.interviewhub.model;

import com.interviewhub.interfaces.Evaluatable;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * MockInterview Model (implements Evaluatable)
 * Represents an independent self-practice mock interview session completed by a Candidate.
 */
public class MockInterview implements Evaluatable {

    private int mockInterviewId;
    private int candidateId;
    private String candidateName;
    private String subject;
    private String difficulty;
    private int totalQuestions;
    private Double overallScore;
    private String status; // IN_PROGRESS, COMPLETED
    private Timestamp startedAt;
    private Timestamp completedAt;
    private List<MockInterviewAnswer> answers = new ArrayList<>();

    public MockInterview() {
    }

    public MockInterview(int mockInterviewId, int candidateId, String subject, String difficulty,
                         int totalQuestions, Double overallScore, String status,
                         Timestamp startedAt, Timestamp completedAt) {
        this.mockInterviewId = mockInterviewId;
        this.candidateId = candidateId;
        this.subject = subject;
        this.difficulty = difficulty;
        this.totalQuestions = totalQuestions;
        this.overallScore = overallScore;
        this.status = status;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    public int getMockInterviewId() {
        return mockInterviewId;
    }

    public void setMockInterviewId(int mockInterviewId) {
        this.mockInterviewId = mockInterviewId;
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

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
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

    public List<MockInterviewAnswer> getAnswers() {
        return answers;
    }

    public void setAnswers(List<MockInterviewAnswer> answers) {
        this.answers = answers != null ? answers : new ArrayList<>();
    }

    @Override
    public boolean isEvaluated() {
        return "COMPLETED".equalsIgnoreCase(status) && overallScore != null;
    }

    @Override
    public String generateEvaluationSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("==============================================================\n");
        sb.append(String.format("  MOCK INTERVIEW SUMMARY (Session #%d)\n", mockInterviewId));
        sb.append("==============================================================\n");
        sb.append(String.format("Subject          : %s%n", subject));
        sb.append(String.format("Difficulty       : %s%n", difficulty));
        sb.append(String.format("Questions        : %d%n", totalQuestions));
        sb.append(String.format("Status           : %s%n", status));
        sb.append(String.format("Overall Score    : %s%n",
                overallScore != null ? String.format("%.2f / 100.00", overallScore) : "Pending"));
        if (completedAt != null) {
            sb.append(String.format("Completed At     : %s%n", completedAt));
        }

        if (answers != null && !answers.isEmpty()) {
            sb.append("--------------------------------------------------------------\n");
            sb.append("Question-by-Question Breakdown:\n");
            int idx = 1;
            for (MockInterviewAnswer ans : answers) {
                sb.append(String.format("  Q%d. %s%n", idx++, ans.getQuestionText() != null ? ans.getQuestionText() : "Question #" + ans.getQuestionId()));
                sb.append(String.format("      Your Answer : %s%n", ans.getCandidateAnswer()));
                sb.append(String.format("      Score       : %.2f / 100.00%n", ans.getScoreAwarded()));
                if (ans.getEvaluationNotes() != null) {
                    sb.append(String.format("      Notes       : %s%n", ans.getEvaluationNotes()));
                }
                if (ans.getSampleAnswer() != null && !ans.getSampleAnswer().isEmpty()) {
                    sb.append(String.format("      Model Hint  : %s%n", ans.getSampleAnswer()));
                }
            }
        }
        sb.append("==============================================================\n");
        return sb.toString();
    }
}
