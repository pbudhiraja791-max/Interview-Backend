package com.interviewhub.features;

import com.interviewhub.interfaces.Evaluatable;
import com.interviewhub.model.MockInterview;
import com.interviewhub.model.MockInterviewAnswer;
import com.interviewhub.model.Question;
import com.interviewhub.model.SkillGapReport;
import com.interviewhub.model.SubjectPerformance;
import com.interviewhub.service.MockInterviewService;
import com.interviewhub.service.SkillGapService;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies Mock Interview Mode evaluation logic, Evaluatable contract,
 * and Skill Gap Analysis classification & progression tracking.
 */
public class MockAndSkillGapTest {

    @Test
    public void testMockInterviewImplementsEvaluatable() {
        MockInterview mock = new MockInterview();
        mock.setMockInterviewId(1);
        mock.setSubject("Java");
        mock.setDifficulty("MEDIUM");
        mock.setTotalQuestions(2);
        mock.setStatus("COMPLETED");
        mock.setOverallScore(84.5);

        assertTrue(mock instanceof Evaluatable);
        assertTrue(mock.isEvaluated());
        assertEquals(84.5, mock.getOverallScore());
        String summary = mock.generateEvaluationSummary();
        assertTrue(summary.contains("Java"));
        assertTrue(summary.contains("84.50"));
    }

    @Test
    public void testMockAnswerEvaluationScoring() {
        MockInterviewService service = new MockInterviewService();

        Question q = new Question(
                1,
                "Explain HashMap internal working and collision resolution in Java.",
                "TECHNICAL",
                "MEDIUM",
                "Java Core",
                "Java",
                "hashCode,equals,bucket,collision,tree,linked list",
                "HashMap uses hashCode to find a bucket and equals to compare keys.",
                1
        );

        MockInterviewAnswer emptyAns = service.evaluateAnswer(q, "   ");
        assertEquals(0.0, emptyAns.getScoreAwarded());

        MockInterviewAnswer weakAns = service.evaluateAnswer(q, "It stores keys.");
        assertTrue(weakAns.getScoreAwarded() < 40.0, "Brief/incomplete answer should score low");

        MockInterviewAnswer strongAns = service.evaluateAnswer(
                q,
                "HashMap computes hashCode to locate the bucket array index, resolves collision with a linked list or balanced tree, and checks equality with equals."
        );
        assertTrue(strongAns.getScoreAwarded() >= 80.0,
                "Comprehensive answer covering key concepts should score >= 80, got: " + strongAns.getScoreAwarded());
    }

    @Test
    public void testSkillGapAnalysisClassificationAndRecommendations() {
        SkillGapService skillGapService = new SkillGapService();

        Map<String, List<Double>> liveTrends = new LinkedHashMap<>();
        liveTrends.put("Java", Arrays.asList(70.0, 88.0)); // Avg 79.0 -> STRONG, +18.0 trend
        liveTrends.put("SQL", Arrays.asList(40.0, 50.0));  // Avg 45.0 -> WEAK, +10.0 trend

        Map<String, List<Double>> mockTrends = new LinkedHashMap<>();
        mockTrends.put("DSA", Collections.singletonList(55.0)); // Avg 55.0 -> WEAK
        mockTrends.put("OOP", Collections.singletonList(68.0)); // Avg 68.0 -> MODERATE

        List<Question> questionBank = Arrays.asList(
                new Question(10, "Explain INNER JOIN vs LEFT JOIN.", "TECHNICAL", "MEDIUM", "Databases", "SQL", "join,null", null, 1),
                new Question(11, "Compare ArrayList vs LinkedList.", "TECHNICAL", "EASY", "Data Structures", "DSA", "array,node", null, 1),
                new Question(12, "Explain HashMap internals.", "TECHNICAL", "MEDIUM", "Java Core", "Java", "hashCode,bucket", null, 1)
        );

        SkillGapReport report = skillGapService.buildReport(1, "Rahul Sharma", liveTrends, mockTrends, questionBank);

        assertEquals(1, report.getStrongAreas().size());
        assertEquals("Java", report.getStrongAreas().get(0).getSubjectName());
        assertEquals(18.0, report.getStrongAreas().get(0).getTrendDelta());

        assertEquals(1, report.getModerateAreas().size());
        assertEquals("OOP", report.getModerateAreas().get(0).getSubjectName());

        assertEquals(2, report.getWeakAreas().size());
        Set<String> weakNames = new HashSet<>();
        for (SubjectPerformance sp : report.getWeakAreas()) {
            weakNames.add(sp.getSubjectName());
        }
        assertTrue(weakNames.contains("SQL"));
        assertTrue(weakNames.contains("DSA"));

        assertFalse(report.getRecommendations().isEmpty());
        assertFalse(report.getRecommendedQuestions().isEmpty());
        String formatted = report.toFormattedReport();
        assertTrue(formatted.contains("SKILL GAP ANALYSIS"));
        assertTrue(formatted.contains("SQL"));
        assertTrue(formatted.contains("DSA"));
    }
}
