package com.interviewhub.service;

import com.interviewhub.dao.MockInterviewDAO;
import com.interviewhub.dao.QuestionDAO;
import com.interviewhub.exceptions.InterviewNotFoundException;
import com.interviewhub.exceptions.UnauthorizedAccessException;
import com.interviewhub.model.MockInterview;
import com.interviewhub.model.MockInterviewAnswer;
import com.interviewhub.model.Question;
import com.interviewhub.utils.InputValidator;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * MockInterview Service Layer
 * Enables candidates to run independent subject-based practice interviews,
 * evaluates responses against structured criteria, and persists session history.
 */
public class MockInterviewService {

    private final QuestionDAO questionDAO = new QuestionDAO();
    private final MockInterviewDAO mockInterviewDAO = new MockInterviewDAO();

    public List<String> getAvailableSubjects() throws SQLException {
        return questionDAO.getAvailableSubjects();
    }

    public List<Question> getPracticeQuestions(String subject, String difficulty, int maxQuestions) throws SQLException {
        String validSubject = InputValidator.validateNonBlank(subject, "Subject");
        List<Question> pool = questionDAO.getQuestionsBySubject(validSubject, difficulty);
        if (pool.isEmpty()) {
            return pool;
        }
        Collections.shuffle(pool);
        int limit = maxQuestions > 0 ? Math.min(maxQuestions, pool.size()) : pool.size();
        return new ArrayList<>(pool.subList(0, limit));
    }

    /**
     * Evaluates a candidate's text answer using keyword coverage (70%) and response depth (30%).
     */
    public MockInterviewAnswer evaluateAnswer(Question question, String rawAnswer) {
        if (question == null) {
            throw new IllegalArgumentException("Question cannot be null.");
        }

        String answer = rawAnswer == null ? "" : rawAnswer.trim();
        if (answer.isEmpty()) {
            return new MockInterviewAnswer(
                    question.getQuestionId(),
                    question.getQuestionText(),
                    question.getDifficulty(),
                    question.getSampleAnswer(),
                    "",
                    0.0,
                    "No answer submitted."
            );
        }

        String lowerAnswer = answer.toLowerCase();
        String[] words = answer.split("\\s+");
        int wordCount = words.length;

        double depthScore;
        if (wordCount >= 30) {
            depthScore = 30.0;
        } else if (wordCount >= 15) {
            depthScore = 23.0;
        } else if (wordCount >= 6) {
            depthScore = 15.0;
        } else {
            depthScore = 6.0;
        }

        double totalScore;
        String notes;
        String rawKeywords = question.getExpectedKeywords();

        if (rawKeywords != null && !rawKeywords.trim().isEmpty()) {
            String[] tokens = rawKeywords.split(",");
            List<String> matched = new ArrayList<>();
            List<String> missed = new ArrayList<>();

            for (String token : tokens) {
                String kw = token.trim().toLowerCase();
                if (kw.isEmpty()) continue;
                if (lowerAnswer.contains(kw)) {
                    matched.add(token.trim());
                } else {
                    missed.add(token.trim());
                }
            }

            int totalKeywords = matched.size() + missed.size();
            double targetDenominator = Math.max(1.0, Math.min(totalKeywords, 5.0));
            double keywordScore = Math.min(70.0, (matched.size() / targetDenominator) * 70.0);

            totalScore = Math.min(100.0, Math.round((keywordScore + depthScore) * 100.0) / 100.0);

            StringBuilder noteBuilder = new StringBuilder();
            noteBuilder.append("Matched ").append(matched.size()).append("/").append(totalKeywords).append(" key concepts");
            if (!matched.isEmpty()) {
                noteBuilder.append(" (").append(String.join(", ", matched.subList(0, Math.min(4, matched.size())))).append(")");
            }
            if (!missed.isEmpty()) {
                noteBuilder.append(". Review: ").append(String.join(", ", missed.subList(0, Math.min(3, missed.size()))));
            }
            notes = noteBuilder.toString();
        } else {
            if (wordCount >= 25) {
                totalScore = 80.0;
            } else if (wordCount >= 12) {
                totalScore = 65.0;
            } else if (wordCount >= 5) {
                totalScore = 45.0;
            } else {
                totalScore = 25.0;
            }
            notes = "Scored on response depth (" + wordCount + " words).";
        }

        return new MockInterviewAnswer(
                question.getQuestionId(),
                question.getQuestionText(),
                question.getDifficulty(),
                question.getSampleAnswer(),
                answer,
                totalScore,
                notes
        );
    }

    /**
     * Completes and persists a mock interview session with its calculated average score.
     */
    public MockInterview completeMockInterview(int candidateId, String subject, String difficulty,
                                               List<MockInterviewAnswer> answers) throws SQLException {
        if (answers == null || answers.isEmpty()) {
            throw new IllegalArgumentException("Cannot complete a mock interview with zero answered questions.");
        }

        double sum = 0.0;
        for (MockInterviewAnswer ans : answers) {
            sum += ans.getScoreAwarded();
        }
        double avgScore = Math.round((sum / answers.size()) * 100.0) / 100.0;

        MockInterview session = new MockInterview();
        session.setCandidateId(candidateId);
        session.setSubject(InputValidator.validateNonBlank(subject, "Subject"));
        session.setDifficulty(difficulty != null && !difficulty.trim().isEmpty() ? difficulty.trim().toUpperCase() : "ALL");
        session.setTotalQuestions(answers.size());
        session.setOverallScore(avgScore);
        session.setStatus("COMPLETED");
        session.setCompletedAt(new Timestamp(System.currentTimeMillis()));
        session.setAnswers(answers);

        mockInterviewDAO.saveCompletedMockInterviewTransaction(session, answers);
        return session;
    }

    public List<MockInterview> getCandidateMockHistory(int candidateId) throws SQLException {
        return mockInterviewDAO.getMockInterviewsByCandidate(candidateId);
    }

    public MockInterview getMockInterviewDetails(int mockInterviewId, int candidateId)
            throws UnauthorizedAccessException, InterviewNotFoundException, SQLException {
        MockInterview session = mockInterviewDAO.getMockInterviewById(mockInterviewId);
        if (session == null) {
            throw new InterviewNotFoundException("Mock Interview #" + mockInterviewId + " does not exist.");
        }
        if (session.getCandidateId() != candidateId) {
            throw new UnauthorizedAccessException("Access denied: You can only view your own mock interview records.");
        }
        return session;
    }
}
