package com.interviewhub.model;

import java.util.Map;

/**
 * Candidate Performance Statistics Model
 * Calculates and formats comprehensive candidate performance metrics across interviews.
 * Handles division by zero, first score comparison, and skill-wise breakdown.
 */
public class CandidateStatistics {

    
    private int candidateId;
    private String candidateName;
    private int totalAttended;
    private int totalCompleted;
    private double averageScore;
    private double highestScore;
    private double lowestScore;
    private Double firstScore;
    private Double latestScore;
    private Double improvementPercentage;
    private String strongestSkill;
    private double strongestSkillScore;
    private String weakestSkill;
    private double weakestSkillScore;
    private Map<String, Double> skillAverages;

    public CandidateStatistics() {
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

    public int getTotalAttended() {
        return totalAttended;
    }

    public void setTotalAttended(int totalAttended) {
        this.totalAttended = totalAttended;
    }

    public int getTotalCompleted() {
        return totalCompleted;
    }

    public void setTotalCompleted(int totalCompleted) {
        this.totalCompleted = totalCompleted;
    }

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }

    public double getHighestScore() {
        return highestScore;
    }

    public void setHighestScore(double highestScore) {
        this.highestScore = highestScore;
    }

    public double getLowestScore() {
        return lowestScore;
    }

    public void setLowestScore(double lowestScore) {
        this.lowestScore = lowestScore;
    }

    public Double getFirstScore() {
        return firstScore;
    }

    public void setFirstScore(Double firstScore) {
        this.firstScore = firstScore;
    }

    public Double getLatestScore() {
        return latestScore;
    }

    public void setLatestScore(Double latestScore) {
        this.latestScore = latestScore;
    }

    public Double getImprovementPercentage() {
        return improvementPercentage;
    }

    public void setImprovementPercentage(Double improvementPercentage) {
        this.improvementPercentage = improvementPercentage;
    }

    public String getStrongestSkill() {
        return strongestSkill;
    }

    public void setStrongestSkill(String strongestSkill) {
        this.strongestSkill = strongestSkill;
    }

    public double getStrongestSkillScore() {
        return strongestSkillScore;
    }

    public void setStrongestSkillScore(double strongestSkillScore) {
        this.strongestSkillScore = strongestSkillScore;
    }

    public String getWeakestSkill() {
        return weakestSkill;
    }

    public void setWeakestSkill(String weakestSkill) {
        this.weakestSkill = weakestSkill;
    }

    public double getWeakestSkillScore() {
        return weakestSkillScore;
    }

    public void setWeakestSkillScore(double weakestSkillScore) {
        this.weakestSkillScore = weakestSkillScore;
    }

    public Map<String, Double> getSkillAverages() {
        return skillAverages;
    }

    public void setSkillAverages(Map<String, Double> skillAverages) {
        this.skillAverages = skillAverages;
    }

    /**
     * Formats a clean, high-level performance summary without overlapping Skill Gap or Placement menus.
     */
    public String toFormattedReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("==============================================================\n");
        sb.append("  PERFORMANCE SUMMARY REPORT\n");
        sb.append(String.format("  Candidate : %s  (ID: %d)%n",
                candidateName != null ? candidateName : "Candidate", candidateId));
        sb.append("==============================================================\n");
        sb.append(String.format("Completed Interviews  : %d (of %d total)%n", totalCompleted, totalAttended));

        if (totalCompleted == 0) {
            sb.append("--------------------------------------------------------------\n");
            sb.append("No completed evaluations recorded yet.\n");
            sb.append("==============================================================\n");
            return sb.toString();
        }

        sb.append(String.format("Average Score         : %.2f / 100.00%n", averageScore));
        sb.append(String.format("Highest Score         : %.2f / 100.00%n", highestScore));
        sb.append(String.format("Lowest Score          : %.2f / 100.00%n", lowestScore));
        sb.append(String.format("Overall Grade         : %s%n", getPerformanceGrade(averageScore)));
        sb.append(String.format("Readiness Status      : %s%n", getReadinessLevel(averageScore)));

        if (firstScore != null && latestScore != null) {
            sb.append("--------------------------------------------------------------\n");
            if (improvementPercentage != null) {
                String prefix = improvementPercentage >= 0 ? "+" : "";
                String trend = improvementPercentage > 5 ? "Improving"
                        : improvementPercentage < -5 ? "Declining" : "Stable";
                sb.append(String.format("Score Progress        : %.2f -> %.2f (%s%.2f%%, %s)%n",
                        firstScore, latestScore, prefix, improvementPercentage, trend));
            } else {
                sb.append(String.format("Score Progress        : %.2f -> %.2f%n", firstScore, latestScore));
            }
        }

        sb.append("==============================================================\n");
        return sb.toString();
    }

    private String getPerformanceGrade(double score) {
        if (score >= 90) return "A+ (Outstanding)";
        if (score >= 80) return "A (Excellent)";
        if (score >= 70) return "B+ (Very Good)";
        if (score >= 60) return "B (Good)";
        if (score >= 50) return "C (Average)";
        if (score >= 40) return "D (Below Average)";
        return "F (Needs Improvement)";
    }

    private String getReadinessLevel(double score) {
        if (score >= 85) return "Placement Ready";
        if (score >= 70) return "Interview Ready";
        if (score >= 55) return "Developing";
        return "Needs Preparation";
    }
}
