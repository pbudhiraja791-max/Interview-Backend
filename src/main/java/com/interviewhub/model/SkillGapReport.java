package com.interviewhub.model;

import java.util.ArrayList;
import java.util.List;

/**
 * SkillGapReport Model
 * Aggregates subject-wise performance, strong/weak competency classification,
 * multi-interview progression, and personalized practice recommendations.
 */
public class SkillGapReport {

    private int candidateId;
    private String candidateName;
    private List<SubjectPerformance> allSubjects = new ArrayList<>();
    private List<SubjectPerformance> strongAreas = new ArrayList<>();
    private List<SubjectPerformance> moderateAreas = new ArrayList<>();
    private List<SubjectPerformance> weakAreas = new ArrayList<>();
    private List<String> recommendations = new ArrayList<>();
    private List<Question> recommendedQuestions = new ArrayList<>();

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

    public List<SubjectPerformance> getAllSubjects() {
        return allSubjects;
    }

    public void setAllSubjects(List<SubjectPerformance> allSubjects) {
        this.allSubjects = allSubjects != null ? allSubjects : new ArrayList<>();
    }

    public List<SubjectPerformance> getStrongAreas() {
        return strongAreas;
    }

    public void setStrongAreas(List<SubjectPerformance> strongAreas) {
        this.strongAreas = strongAreas != null ? strongAreas : new ArrayList<>();
    }

    public List<SubjectPerformance> getModerateAreas() {
        return moderateAreas;
    }

    public void setModerateAreas(List<SubjectPerformance> moderateAreas) {
        this.moderateAreas = moderateAreas != null ? moderateAreas : new ArrayList<>();
    }

    public List<SubjectPerformance> getWeakAreas() {
        return weakAreas;
    }

    public void setWeakAreas(List<SubjectPerformance> weakAreas) {
        this.weakAreas = weakAreas != null ? weakAreas : new ArrayList<>();
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations != null ? recommendations : new ArrayList<>();
    }

    public List<Question> getRecommendedQuestions() {
        return recommendedQuestions;
    }

    public void setRecommendedQuestions(List<Question> recommendedQuestions) {
        this.recommendedQuestions = recommendedQuestions != null ? recommendedQuestions : new ArrayList<>();
    }

    public String toFormattedReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================================\n");
        sb.append("  SKILL GAP ANALYSIS & IMPROVEMENT REPORT\n");
        sb.append(String.format("  Candidate: %s (ID: %d)%n",
                candidateName != null ? candidateName : "Candidate", candidateId));
        sb.append("==================================================================\n");

        if (allSubjects.isEmpty()) {
            sb.append("No AI interview, mock interview, or historical skill scores recorded yet.\n");
            sb.append("Tip: Complete an AI Interview or Mock Practice session first.\n");
            sb.append("==================================================================\n");
            return sb.toString();
        }

        if (!recommendations.isEmpty()) {
            sb.append("\nACTIONABLE IMPROVEMENT SUGGESTIONS:\n");
            sb.append("------------------------------------------------------------------\n");
            int idx = 1;
            for (String rec : recommendations) {
                sb.append(String.format("  %d. %s%n", idx++, rec));
            }
        }

        if (!recommendedQuestions.isEmpty()) {
            sb.append("\nRECOMMENDED PRACTICE QUESTIONS (FROM QUESTION BANK):\n");
            sb.append("------------------------------------------------------------------\n");
            for (Question q : recommendedQuestions) {
                sb.append(String.format("  - [%s | %s] %s%n",
                        q.getSubject() != null ? q.getSubject() : q.getSpecialization(),
                        q.getDifficulty(), q.getQuestionText()));
            }
        }

        sb.append("==================================================================\n");
        return sb.toString();
    }
}
