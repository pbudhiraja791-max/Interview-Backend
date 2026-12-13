package com.interviewhub.model;

import java.sql.Timestamp;

/**
 * MockInterviewAnswer Model
 * Represents a candidate's submitted answer and score for a single question in a mock interview.
 */
public class MockInterviewAnswer {

    private int answerId;
    private int mockInterviewId;
    private int questionId;
    private String questionText;
    private String difficulty;
    private String sampleAnswer;
    private String candidateAnswer;
    private double scoreAwarded;
    private String evaluationNotes;
    private Timestamp answeredAt;

    public MockInterviewAnswer() {
    }

    public MockInterviewAnswer(int questionId, String questionText, String difficulty,
                               String sampleAnswer, String candidateAnswer,
                               double scoreAwarded, String evaluationNotes) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.difficulty = difficulty;
        this.sampleAnswer = sampleAnswer;
        this.candidateAnswer = candidateAnswer;
        this.scoreAwarded = scoreAwarded;
        this.evaluationNotes = evaluationNotes;
    }

    public int getAnswerId() {
        return answerId;
    }

    public void setAnswerId(int answerId) {
        this.answerId = answerId;
    }

    public int getMockInterviewId() {
        return mockInterviewId;
    }

    public void setMockInterviewId(int mockInterviewId) {
        this.mockInterviewId = mockInterviewId;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getSampleAnswer() {
        return sampleAnswer;
    }

    public void setSampleAnswer(String sampleAnswer) {
        this.sampleAnswer = sampleAnswer;
    }

    public String getCandidateAnswer() {
        return candidateAnswer;
    }

    public void setCandidateAnswer(String candidateAnswer) {
        this.candidateAnswer = candidateAnswer;
    }

    public double getScoreAwarded() {
        return scoreAwarded;
    }

    public void setScoreAwarded(double scoreAwarded) {
        this.scoreAwarded = scoreAwarded;
    }

    public String getEvaluationNotes() {
        return evaluationNotes;
    }

    public void setEvaluationNotes(String evaluationNotes) {
        this.evaluationNotes = evaluationNotes;
    }

    public Timestamp getAnsweredAt() {
        return answeredAt;
    }

    public void setAnsweredAt(Timestamp answeredAt) {
        this.answeredAt = answeredAt;
    }
}
