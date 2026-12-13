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
            sb.append("No live interview skill scores or mock interview scores recorded yet.\n");
            sb.append("Tip: Complete a Mock Interview or attend a scheduled interview first.\n");
            sb.append("==================================================================\n");
            return sb.toString();
        }

        sb.append("\nSUBJECT / SKILL-WISE PERFORMANCE BREAKDOWN:\n");
        sb.append("------------------------------------------------------------------\n");
        for (SubjectPerformance sp : allSubjects) {
            String trendStr = sp.getAttemptCount() > 1
                    ? String.format("%s%.1f pts (%.0f -> %.0f)",
                            sp.getTrendDelta() >= 0 ? "+" : "",
                            sp.getTrendDelta(), sp.getFirstScore(), sp.getLatestScore())
                    : "Single attempt";
            sb.append(String.format("  %-22s | Avg: %5.1f%% %s | %-8s | %s (%s)%n",
                    sp.getSubjectName(), sp.getAverageScore(), buildBar(sp.getAverageScore()),
                    sp.getProficiencyLevel(), trendStr, sp.getDataSource()));
        }

        sb.append("\nSTRENGTHS & IMPROVEMENT AREAS:\n");
        sb.append("------------------------------------------------------------------\n");
        sb.append("  Strong Areas (>= 75%)       : ");
        sb.append(strongAreas.isEmpty() ? "None yet" : joinNames(strongAreas)).append("\n");

        sb.append("  Developing Areas (60-74%)   : ");
        sb.append(moderateAreas.isEmpty() ? "None" : joinNames(moderateAreas)).append("\n");

        sb.append("  Weak / Priority Gaps (< 60%): ");
        sb.append(weakAreas.isEmpty() ? "None detected!" : joinNames(weakAreas)).append("\n");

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

    private String joinNames(List<SubjectPerformance> items) {
        List<String> parts = new ArrayList<>();
        for (SubjectPerformance sp : items) {
            parts.add(String.format("%s (%.1f%%)", sp.getSubjectName(), sp.getAverageScore()));
        }
        return String.join(", ", parts);
    }

    private String buildBar(double score) {
        int filled = Math.min(10, Math.max(0, (int) Math.round(score / 10.0)));
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 10; i++) {
            bar.append(i < filled ? "#" : "-");
        }
        bar.append("]");
        return bar.toString();
    }
}
