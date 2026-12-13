package com.interviewhub.service;

import com.interviewhub.dao.AIInterviewDAO;
import com.interviewhub.dao.CandidateDAO;
import com.interviewhub.dao.FeedbackDAO;
import com.interviewhub.dao.MockInterviewDAO;
import com.interviewhub.dao.QuestionDAO;
import com.interviewhub.dao.SkillAnalysisDAO;
import com.interviewhub.model.Candidate;
import com.interviewhub.model.Question;
import com.interviewhub.model.SkillGapReport;
import com.interviewhub.model.SubjectPerformance;

import java.sql.SQLException;
import java.util.*;

/**
 * SkillGap Service Layer
 * Analyzes candidate scores across both live interviews (skill_scores) and mock interviews,
 * classifies strong/developing/weak technical areas, tracks multi-attempt progression,
 * and produces targeted study & practice recommendations.
 */
public class SkillGapService {

    public static final double STRONG_THRESHOLD = 75.0;
    public static final double WEAK_THRESHOLD = 60.0;

    private final CandidateDAO candidateDAO = new CandidateDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();
    private final MockInterviewDAO mockInterviewDAO = new MockInterviewDAO();
    private final AIInterviewDAO aiInterviewDAO = new AIInterviewDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final SkillAnalysisDAO skillAnalysisDAO = new SkillAnalysisDAO();

    public SkillGapReport analyzeCandidateSkillGaps(int candidateId) throws SQLException {
        Candidate candidate = candidateDAO.getCandidateById(candidateId);
        String name = candidate != null ? candidate.getName() : "Candidate #" + candidateId;

        Map<String, List<Double>> liveTrends = feedbackDAO.getSkillScoreTrendByCandidate(candidateId);
        Map<String, List<Double>> mockTrends = mockInterviewDAO.getChronologicalSubjectScores(candidateId);
        Map<String, List<Double>> aiTrends = aiInterviewDAO.getSkillScoresTrendByCandidate(candidateId);
        List<Question> questionBank = questionDAO.getAllQuestions();

        SkillGapReport report = buildReport(candidateId, name, liveTrends, mockTrends, aiTrends, questionBank);
        if (!report.getAllSubjects().isEmpty()) {
            skillAnalysisDAO.saveOrUpdateCandidateAnalysis(candidateId, report.getAllSubjects());
        }
        return report;
    }

    public SkillGapReport buildReport(int candidateId, String candidateName,
                                      Map<String, List<Double>> liveSkillTrends,
                                      Map<String, List<Double>> mockSubjectTrends,
                                      List<Question> questionBank) {
        return buildReport(candidateId, candidateName, liveSkillTrends, mockSubjectTrends, null, questionBank);
    }

    /**
     * Pure analytical engine using Java Collections to merge multi-source scores
     * (AI Interviews, Mock Interviews, and historical evaluations), compute trends,
     * detect skill gaps, and map relevant practice questions.
     */
    public SkillGapReport buildReport(int candidateId, String candidateName,
                                      Map<String, List<Double>> liveSkillTrends,
                                      Map<String, List<Double>> mockSubjectTrends,
                                      Map<String, List<Double>> aiSkillTrends,
                                      List<Question> questionBank) {
        SkillGapReport report = new SkillGapReport();
        report.setCandidateId(candidateId);
        report.setCandidateName(candidateName);

        // Normalize subject names case-insensitively while retaining clean display casing
        Map<String, String> displayNames = new LinkedHashMap<>();
        Map<String, List<Double>> mergedScores = new LinkedHashMap<>();
        Map<String, Set<String>> sources = new LinkedHashMap<>();

        mergeSourceTrends(liveSkillTrends, "Live", displayNames, mergedScores, sources);
        mergeSourceTrends(mockSubjectTrends, "Mock", displayNames, mergedScores, sources);
        mergeSourceTrends(aiSkillTrends, "AI", displayNames, mergedScores, sources);

        List<SubjectPerformance> allSubjects = new ArrayList<>();
        List<SubjectPerformance> strong = new ArrayList<>();
        List<SubjectPerformance> moderate = new ArrayList<>();
        List<SubjectPerformance> weak = new ArrayList<>();

        for (Map.Entry<String, List<Double>> entry : mergedScores.entrySet()) {
            String key = entry.getKey();
            List<Double> scores = entry.getValue();
            double sum = 0.0;
            for (double sc : scores) {
                sum += sc;
            }
            double avg = Math.round((sum / scores.size()) * 100.0) / 100.0;
            double first = scores.get(0);
            double latest = scores.get(scores.size() - 1);
            double delta = scores.size() > 1 ? Math.round((latest - first) * 100.0) / 100.0 : 0.0;

            String tier;
            if (avg >= STRONG_THRESHOLD) {
                tier = "STRONG";
            } else if (avg >= WEAK_THRESHOLD) {
                tier = "MODERATE";
            } else {
                tier = "WEAK";
            }

            String srcLabel = String.join(" + ", sources.get(key));
            SubjectPerformance sp = new SubjectPerformance(
                    displayNames.get(key), avg, first, latest, scores.size(), delta, tier, srcLabel);
            allSubjects.add(sp);

            if ("STRONG".equals(tier)) {
                strong.add(sp);
            } else if ("MODERATE".equals(tier)) {
                moderate.add(sp);
            } else {
                weak.add(sp);
            }
        }

        // Sort weakest first so priority improvement areas stand out clearly
        Comparator<SubjectPerformance> byAvgAsc = Comparator.comparingDouble(SubjectPerformance::getAverageScore);
        allSubjects.sort(byAvgAsc);
        weak.sort(byAvgAsc);
        moderate.sort(byAvgAsc);
        strong.sort(Comparator.comparingDouble(SubjectPerformance::getAverageScore).reversed());

        report.setAllSubjects(allSubjects);
        report.setStrongAreas(strong);
        report.setModerateAreas(moderate);
        report.setWeakAreas(weak);

        List<String> recommendations = generateRecommendations(weak, moderate, strong);
        report.setRecommendations(recommendations);

        List<Question> practiceQuestions = findRecommendedQuestions(weak, moderate, questionBank);
        report.setRecommendedQuestions(practiceQuestions);

        return report;
    }

    private void mergeSourceTrends(Map<String, List<Double>> sourceMap, String sourceTag,
                                   Map<String, String> displayNames,
                                   Map<String, List<Double>> mergedScores,
                                   Map<String, Set<String>> sources) {
        if (sourceMap == null) return;
        for (Map.Entry<String, List<Double>> entry : sourceMap.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue().isEmpty()) continue;
            String key = entry.getKey().trim().toLowerCase();
            displayNames.putIfAbsent(key, entry.getKey().trim());
            mergedScores.computeIfAbsent(key, k -> new ArrayList<>()).addAll(entry.getValue());
            sources.computeIfAbsent(key, k -> new LinkedHashSet<>()).add(sourceTag);
        }
    }

    private List<String> generateRecommendations(List<SubjectPerformance> weak,
                                                 List<SubjectPerformance> moderate,
                                                 List<SubjectPerformance> strong) {
        List<String> recs = new ArrayList<>();

        for (SubjectPerformance sp : weak) {
            recs.add(String.format(
                    "PRIORITY FOCUS [%s - %.1f%%]: Take a Mock Interview in '%s' and focus on core concepts & terminology.",
                    sp.getSubjectName(), sp.getAverageScore(), sp.getSubjectName()));
        }

        for (SubjectPerformance sp : moderate) {
            if (sp.getAttemptCount() > 1 && sp.getTrendDelta() < 0) {
                recs.add(String.format(
                        "DECLINING TREND [%s - %.1f%%, %.1f pts]: Review recent mistakes and attempt MEDIUM/HARD practice questions.",
                        sp.getSubjectName(), sp.getAverageScore(), sp.getTrendDelta()));
            } else {
                recs.add(String.format(
                        "NEXT MILESTONE [%s - %.1f%%]: Practice intermediate problems to cross the 75%% Strong threshold.",
                        sp.getSubjectName(), sp.getAverageScore()));
            }
        }

        if (weak.isEmpty() && moderate.isEmpty() && !strong.isEmpty()) {
            recs.add("Excellent performance across all evaluated skills! Challenge yourself with HARD difficulty Mock Interviews.");
        }

        return recs;
    }

    private List<Question> findRecommendedQuestions(List<SubjectPerformance> weak,
                                                    List<SubjectPerformance> moderate,
                                                    List<Question> questionBank) {
        List<Question> matched = new ArrayList<>();
        if (questionBank == null || questionBank.isEmpty()) {
            return matched;
        }

        List<SubjectPerformance> targets = new ArrayList<>(weak);
        if (targets.isEmpty()) {
            targets.addAll(moderate);
        }

        Set<Integer> addedIds = new HashSet<>();
        for (SubjectPerformance sp : targets) {
            String targetName = sp.getSubjectName().toLowerCase();
            int countForSubject = 0;
            for (Question q : questionBank) {
                String qSubject = q.getSubject() != null ? q.getSubject().toLowerCase() : "";
                String qSpec = q.getSpecialization() != null ? q.getSpecialization().toLowerCase() : "";
                if ((qSubject.equals(targetName) || qSpec.contains(targetName) || targetName.contains(qSubject))
                        && !qSubject.isEmpty() && !"general".equals(qSubject)) {
                    if (addedIds.add(q.getQuestionId())) {
                        matched.add(q);
                        countForSubject++;
                    }
                    if (countForSubject >= 2) break;
                }
            }
        }
        return matched;
    }
}
