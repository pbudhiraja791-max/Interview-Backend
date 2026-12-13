package com.interviewhub.interfaces;

import com.interviewhub.model.AIInterviewAnswer;
import com.interviewhub.model.AIInterviewSession;
import com.interviewhub.model.Question;

import java.util.List;

/**
 * Interface: AIInterviewEngine
 * Abstraction for AI-driven interview question generation, answer evaluation,
 * and comprehensive session feedback synthesis.
 */
public interface AIInterviewEngine {

    /**
     * Identifies the active engine mode (e.g., LOCAL_AI or EXTERNAL_AI).
     */
    String getEngineMode();

    /**
     * Selects and/or generates role- and skill-specific interview questions.
     */
    List<Question> generateQuestions(String jobRole, List<String> skills, String difficulty,
                                     int count, List<Question> existingBank);

    /**
     * Evaluates a single candidate response for relevance, technical accuracy, strengths, and gaps.
     */
    AIInterviewAnswer evaluateAnswer(Question question, String jobRole, String candidateAnswer);

    /**
     * Populates overall score, strengths summary, weaknesses summary, and detailed feedback on a session.
     */
    void generateSessionSummary(AIInterviewSession session);
}
