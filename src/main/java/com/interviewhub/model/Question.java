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
    private String expectedKeywords; // Comma-separated evaluation keywords
    private String sampleAnswer;
    private Integer createdBy;

    public Question() {
        this.subject = "General";
    }

    public Question(int questionId, String questionText, String category,
                    String difficulty, String specialization, Integer createdBy) {
        this(questionId, questionText, category, difficulty, specialization, "General", null, null, createdBy);
    }

    public Question(int questionId, String questionText, String category,
                    String difficulty, String specialization, String subject,
                    String expectedKeywords, String sampleAnswer, Integer createdBy) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.category = category;
        this.difficulty = difficulty;
        this.specialization = specialization;
        this.subject = (subject != null && !subject.trim().isEmpty()) ? subject.trim() : "General";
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
