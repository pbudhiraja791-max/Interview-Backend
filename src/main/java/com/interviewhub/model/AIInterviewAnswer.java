package com.interviewhub.model;

import java.sql.Timestamp;

/**
 * AIInterviewAnswer Model
 * Represents a single question-answer evaluation produced by the AI Interviewer.
 */
public class AIInterviewAnswer {

    private int answerId;
    private int sessionId;
    private int questionId;
    private String questionText;
    private String skillTag;
    private String candidateAnswer;
    private double scoreAwarded;
    private String aiFeedback;
    private String strengthPoint;
    private String weaknessPoint;
    private Timestamp answeredAt;

    public AIInterviewAnswer() {
    }

    public AIInterviewAnswer(int questionId, String questionText, String skillTag,
                             String candidateAnswer, double scoreAwarded,
                             String aiFeedback, String strengthPoint, String weaknessPoint) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.skillTag = skillTag;
        this.candidateAnswer = candidateAnswer;
        this.scoreAwarded = scoreAwarded;
        this.aiFeedback = aiFeedback;
        this.strengthPoint = strengthPoint;
        this.weaknessPoint = weaknessPoint;
    }

    public int getAnswerId() {
        return answerId;
    }

    public void setAnswerId(int answerId) {
        this.answerId = answerId;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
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

    public String getSkillTag() {
        return skillTag;
    }

    public void setSkillTag(String skillTag) {
        this.skillTag = skillTag;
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

    public String getAiFeedback() {
        return aiFeedback;
    }

    public void setAiFeedback(String aiFeedback) {
        this.aiFeedback = aiFeedback;
    }

    public String getStrengthPoint() {
        return strengthPoint;
    }

    public void setStrengthPoint(String strengthPoint) {
        this.strengthPoint = strengthPoint;
    }

    public String getWeaknessPoint() {
        return weaknessPoint;
    }

    public void setWeaknessPoint(String weaknessPoint) {
        this.weaknessPoint = weaknessPoint;
    }

    public Timestamp getAnsweredAt() {
        return answeredAt;
    }

    public void setAnsweredAt(Timestamp answeredAt) {
        this.answeredAt = answeredAt;
    }
}
