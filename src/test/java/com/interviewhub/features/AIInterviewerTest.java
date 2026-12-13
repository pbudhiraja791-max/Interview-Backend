package com.interviewhub.features;

import com.interviewhub.interfaces.AIInterviewEngine;
import com.interviewhub.interfaces.Evaluatable;
import com.interviewhub.model.AIInterviewAnswer;
import com.interviewhub.model.AIInterviewSession;
import com.interviewhub.model.Question;
import com.interviewhub.model.SkillGapReport;
import com.interviewhub.service.ExternalAIProvider;
import com.interviewhub.service.LocalAIEngine;
import com.interviewhub.service.SkillGapService;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies the AI Interviewer Engine, AIInterviewSession Evaluatable contract,
 * role/skill question generation, answer evaluation (strengths/weaknesses/score),
 * and AI-integrated Skill Gap Analysis.
 */
public class AIInterviewerTest {

    @Test
    public void testAISessionImplementsEvaluatable() {
        AIInterviewSession session = new AIInterviewSession();
        session.setSessionId(1);
        session.setCandidateId(1);
        session.setJobRole("Backend Developer");
        session.setTargetSkills("Java, SQL");
        session.setDifficulty("MEDIUM");
        session.setEvaluationMode("LOCAL_AI");
        session.setStatus("COMPLETED");
        session.setOverallScore(88.0);
        session.setStrengthsSummary("Strong Java concurrency skills.");
        session.setWeaknessesSummary("Refine SQL indexing trade-offs.");
        session.setDetailedFeedback("Overall solid backend readiness.");

        assertTrue(session instanceof Evaluatable);
        assertTrue(session.isEvaluated());
        assertEquals(88.0, session.getOverallScore());
        String summary = session.generateEvaluationSummary();
        assertTrue(summary.contains("Backend Developer"));
        assertTrue(summary.contains("88.00"));
    }

    @Test
    public void testLocalAIEngineQuestionGenerationAndEvaluation() {
        AIInterviewEngine engine = new LocalAIEngine();
        assertEquals("LOCAL_AI", engine.getEngineMode());

        List<Question> bank = Arrays.asList(
                new Question(1, "Explain HashMap internals in Java.", "TECHNICAL", "MEDIUM", "Java Core", "Java", "Backend Developer",
                        "hashCode,equals,bucket,collision,tree", null, 1),
                new Question(2, "Explain ACID properties in SQL.", "TECHNICAL", "MEDIUM", "Databases", "SQL", "Backend Developer",
                        "atomicity,consistency,isolation,durability,rollback", null, 1)
        );

        // Request 3 questions including an uncovered skill ("Docker") so dynamic synthesis is also exercised
        List<Question> generated = engine.generateQuestions("Backend Developer",
                Arrays.asList("Java", "SQL", "Docker"), "MEDIUM", 3, bank);
        assertEquals(3, generated.size());

        // Evaluate empty, partial, and strong answers
        AIInterviewAnswer emptyEval = engine.evaluateAnswer(bank.get(0), "Backend Developer", "");
        assertEquals(0.0, emptyEval.getScoreAwarded());
        assertTrue(emptyEval.getWeaknessPoint().contains("Missing"));

        AIInterviewAnswer strongEval = engine.evaluateAnswer(bank.get(0), "Backend Developer",
                "HashMap uses hashCode to determine the bucket array index because it enables O(1) lookup, resolves collision via linked list or balanced tree, and compares keys with equals.");
        assertTrue(strongEval.getScoreAwarded() >= 75.0,
                "Expected strong technical answer >= 75, got: " + strongEval.getScoreAwarded());
        assertNotNull(strongEval.getStrengthPoint());
        assertNotNull(strongEval.getAiFeedback());

        // Verify session summary generation
        AIInterviewSession session = new AIInterviewSession();
        session.setJobRole("Backend Developer");
        session.setTargetSkills("Java, SQL");
        session.setAnswers(Arrays.asList(strongEval,
                engine.evaluateAnswer(bank.get(1), "Backend Developer", "ACID is database property.")));
        engine.generateSessionSummary(session);

        assertNotNull(session.getOverallScore());
        assertTrue(session.getStrengthsSummary().contains("Java"));
        assertTrue(session.getWeaknessesSummary().contains("SQL"));
        assertTrue(session.getDetailedFeedback().contains("Backend Developer"));
    }

    @Test
    public void testExternalAIProviderSafeFallbackWithoutHardcodedKey() {
        ExternalAIProvider provider = new ExternalAIProvider();
        // When no AI_API_KEY env var is set, provider must safely fall back to LOCAL_AI
        if (!provider.isConfigured()) {
            assertEquals("LOCAL_AI", provider.getEngineMode());
        }
        Question q = new Question(1, "Explain polymorphism.", "TECHNICAL", "EASY", "OOP", "OOP", "Software Engineer",
                "overriding,overloading,runtime,compile-time", null, 1);
        AIInterviewAnswer eval = provider.evaluateAnswer(q, "Software Engineer",
                "Runtime polymorphism uses method overriding while compile-time polymorphism uses method overloading.");
        assertTrue(eval.getScoreAwarded() > 0.0);
    }

    @Test
    public void testSkillGapMergesAIScores() {
        SkillGapService service = new SkillGapService();
        Map<String, List<Double>> aiTrends = new LinkedHashMap<>();
        aiTrends.put("Java", Arrays.asList(78.0, 92.0));
        aiTrends.put("SQL", Collections.singletonList(44.0));

        SkillGapReport report = service.buildReport(1, "Candidate", null, null, aiTrends, Collections.emptyList());
        assertEquals(1, report.getStrongAreas().size());
        assertEquals("Java", report.getStrongAreas().get(0).getSubjectName());
        assertEquals(14.0, report.getStrongAreas().get(0).getTrendDelta());
        assertEquals(1, report.getWeakAreas().size());
        assertEquals("SQL", report.getWeakAreas().get(0).getSubjectName());
    }
}
