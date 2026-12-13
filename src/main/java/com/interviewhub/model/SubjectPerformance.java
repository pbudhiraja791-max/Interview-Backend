package com.interviewhub.model;

/**
 * SubjectPerformance Model
 * Holds aggregated score, attempt count, trend delta, and proficiency classification
 * for a single technical/behavioral skill or subject.
 */
public class SubjectPerformance {

    private String subjectName;
    private double averageScore;
    private double firstScore;
    private double latestScore;
    private int attemptCount;
    private double trendDelta;
    private String proficiencyLevel; // STRONG, MODERATE, WEAK
    private String dataSource;       // Live Interview, Mock Interview, Live + Mock

    public SubjectPerformance() {
    }

    public SubjectPerformance(String subjectName, double averageScore, double firstScore,
                              double latestScore, int attemptCount, double trendDelta,
                              String proficiencyLevel, String dataSource) {
        this.subjectName = subjectName;
        this.averageScore = averageScore;
        this.firstScore = firstScore;
        this.latestScore = latestScore;
        this.attemptCount = attemptCount;
        this.trendDelta = trendDelta;
        this.proficiencyLevel = proficiencyLevel;
        this.dataSource = dataSource;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }

    public double getFirstScore() {
        return firstScore;
    }

    public void setFirstScore(double firstScore) {
        this.firstScore = firstScore;
    }

    public double getLatestScore() {
        return latestScore;
    }

    public void setLatestScore(double latestScore) {
        this.latestScore = latestScore;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(int attemptCount) {
        this.attemptCount = attemptCount;
    }

    public double getTrendDelta() {
        return trendDelta;
    }

    public void setTrendDelta(double trendDelta) {
        this.trendDelta = trendDelta;
    }

    public String getProficiencyLevel() {
        return proficiencyLevel;
    }

    public void setProficiencyLevel(String proficiencyLevel) {
        this.proficiencyLevel = proficiencyLevel;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public String toString() {
        return String.format("%s: Avg %.2f%% (%s, %d attempts)", subjectName, averageScore, proficiencyLevel, attemptCount);
    }
}
