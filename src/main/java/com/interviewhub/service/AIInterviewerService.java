package com.interviewhub.service;

import com.interviewhub.dao.AIInterviewDAO;
import com.interviewhub.dao.QuestionDAO;
import com.interviewhub.exceptions.InterviewNotFoundException;
import com.interviewhub.exceptions.UnauthorizedAccessException;
import com.interviewhub.interfaces.AIInterviewEngine;
import com.interviewhub.model.AIInterviewAnswer;
import com.interviewhub.model.AIInterviewSession;
import com.interviewhub.model.Question;
import com.interviewhub.utils.InputValidator;


import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * AIInterviewer Service Layer
 * Replaces human interviewer scheduling/evaluation with an interactive AI Interviewer
 * that generates role- & skill-based questions, evaluates answers, scores responses,
 * detects strengths & weaknesses, and persists everything to MySQL.
 */
public class AIInterviewerService {

    private final AIInterviewEngine aiEngine;
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final AIInterviewDAO aiInterviewDAO = new AIInterviewDAO();
    private final SkillGapService skillGapService = new SkillGapService();

    public AIInterviewerService() {
        ExternalAIProvider external = new ExternalAIProvider();
        this.aiEngine = external.isConfigured() ? external : new LocalAIEngine();
    }

    public AIInterviewerService(AIInterviewEngine customEngine) {
        this.aiEngine = customEngine != null ? customEngine : new LocalAIEngine();
    }

    public String getActiveEngineMode() {
        return aiEngine.getEngineMode();
    }

    public List<String> getAvailableJobRoles() throws SQLException {
        return questionDAO.getAvailableJobRoles();
    }

    public List<String> getAvailableSkills() throws SQLException {
        return questionDAO.getAvailableSubjects();
    }

    /**
     * Prepares role- and skill-tailored questions; persists any AI-synthesized questions into MySQL
     * so every asked question has a valid database foreign key.
     */
    public List<Question> prepareInterviewQuestions(String jobRole, List<String> skills,
                                                    String difficulty, int count) throws SQLException {
        String validRole = InputValidator.validateNonBlank(jobRole, "Job Role");
        List<Question> existingBank = questionDAO.getAllQuestions();
        List<Question> generated = aiEngine.generateQuestions(validRole, skills, difficulty, count, existingBank);

        for (Question q : generated) {
            if (q.getQuestionId() == 0) {
                int savedId = questionDAO.createQuestion(q);
                q.setQuestionId(savedId);
            }
        }
        return generated;
    }

    public AIInterviewAnswer evaluateSingleAnswer(Question question, String jobRole, String candidateAnswer) {
        return aiEngine.evaluateAnswer(question, jobRole, candidateAnswer);
    }

    /**
     * Finalizes the AI Interview session, computes strengths/weaknesses/detailed feedback,
     * persists the session and answers atomically, and updates Skill Gap Analysis in MySQL.
     */
    public AIInterviewSession completeAISession(int candidateId, String jobRole, List<String> skills,
                                                String difficulty, List<AIInterviewAnswer> answers)
            throws SQLException {
        if (answers == null || answers.isEmpty()) {
            throw new IllegalArgumentException("Cannot complete an AI interview with zero answers.");
        }

        String validRole = InputValidator.validateNonBlank(jobRole, "Job Role");
        String skillsLabel = (skills != null && !skills.isEmpty()) ? String.join(", ", skills) : "General";
        String diffLabel = (difficulty != null && !difficulty.trim().isEmpty()) ? difficulty.trim().toUpperCase() : "MEDIUM";

        AIInterviewSession session = new AIInterviewSession();
        session.setCandidateId(candidateId);
        session.setJobRole(validRole);
        session.setTargetSkills(skillsLabel);
        session.setDifficulty(diffLabel);
        session.setTotalQuestions(answers.size());
        session.setEvaluationMode(aiEngine.getEngineMode());
        session.setStatus("COMPLETED");
        session.setCompletedAt(new Timestamp(System.currentTimeMillis()));
        session.setAnswers(answers);

        aiEngine.generateSessionSummary(session);
        aiInterviewDAO.saveCompletedSessionTransaction(session, answers);

        // Automatically refresh persisted AI Skill Gap Analysis snapshot in MySQL
        skillGapService.analyzeCandidateSkillGaps(candidateId);

        return session;
    }

    public List<AIInterviewSession> getCandidateAISessions(int candidateId) throws SQLException {
        return aiInterviewDAO.getSessionsByCandidate(candidateId);
    }

    public AIInterviewSession getAISessionDetails(int sessionId, int candidateId)
            throws UnauthorizedAccessException, InterviewNotFoundException, SQLException {
        AIInterviewSession session = aiInterviewDAO.getSessionById(sessionId);
        if (session == null) {
            throw new InterviewNotFoundException("AI Interview Session #" + sessionId + " does not exist.");
        }
        if (session.getCandidateId() != candidateId) {
            throw new UnauthorizedAccessException("Access denied: You can only view your own AI interview sessions.");
        }
        return session;
    }
}
