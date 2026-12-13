package com.interviewhub.model;

/**
 * Question Model
 * Represents a question in the InterviewHub question bank.
 */
public class Question {

    private int questionId;
    private String questionText;
    private String category; // TECHNICAL, HR
    private String difficulty; // EASY, MEDIUM, HARD
    private String specialization;
    private String subject; // e.g., Java, SQL, DSA, OOP, HR
    private String jobRole; // e.g., Backend Developer, Software Engineer, All Roles
    private String expectedKeywords; // Comma-separated evaluation keywords
    private String sampleAnswer;
    private Integer createdBy;

    public Question() {
        this.subject = "General";
        this.jobRole = "Software Engineer";
    }

    public Question(int questionId, String questionText, String category,
                    String difficulty, String specialization, Integer createdBy) {
        this(questionId, questionText, category, difficulty, specialization, "General", "Software Engineer", null, null, createdBy);
    }

    public Question(int questionId, String questionText, String category,
                    String difficulty, String specialization, String subject,
                    String expectedKeywords, String sampleAnswer, Integer createdBy) {
        this(questionId, questionText, category, difficulty, specialization, subject, "Software Engineer", expectedKeywords, sampleAnswer, createdBy);
    }

    public Question(int questionId, String questionText, String category,
                    String difficulty, String specialization, String subject, String jobRole,
                    String expectedKeywords, String sampleAnswer, Integer createdBy) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.category = category;
        this.difficulty = difficulty;
        this.specialization = specialization;
        this.subject = (subject != null && !subject.trim().isEmpty()) ? subject.trim() : "General";
        this.jobRole = (jobRole != null && !jobRole.trim().isEmpty()) ? jobRole.trim() : "Software Engineer";
        this.expectedKeywords = expectedKeywords;
        this.sampleAnswer = sampleAnswer;
        this.createdBy = createdBy;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = (subject != null && !subject.trim().isEmpty()) ? subject.trim() : "General";
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = (jobRole != null && !jobRole.trim().isEmpty()) ? jobRole.trim() : "Software Engineer";
    }

    public String getExpectedKeywords() {
        return expectedKeywords;
    }

    public void setExpectedKeywords(String expectedKeywords) {
        this.expectedKeywords = expectedKeywords;
    }

    public String getSampleAnswer() {
        return sampleAnswer;
    }

    public void setSampleAnswer(String sampleAnswer) {
        this.sampleAnswer = sampleAnswer;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public String toString() {
        return String.format("[#%d | %s | %s | %s | %s] %s",
                questionId, category, subject != null ? subject : "General", difficulty, specialization, questionText);
    }
}
