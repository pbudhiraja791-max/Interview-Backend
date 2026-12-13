package com.interviewhub.service;

import com.interviewhub.interfaces.AIInterviewEngine;
import com.interviewhub.model.AIInterviewAnswer;
import com.interviewhub.model.AIInterviewSession;
import com.interviewhub.model.Question;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ExternalAIProvider (implements AIInterviewEngine)
 * Optional secure HTTP integration for an external OpenAI-compatible LLM API.
 * Reads API keys strictly from environment variables (AI_API_KEY) or git-ignored config files,
 * never hardcoding credentials, and automatically falls back to LocalAIEngine when unconfigured.
 */
public class ExternalAIProvider implements AIInterviewEngine {

    private static final String DEFAULT_API_URL = "https://api.openai.com/v1/chat/completions";
    private static final String DEFAULT_MODEL = "gpt-4o-mini";

    private final LocalAIEngine fallbackEngine = new LocalAIEngine();
    private final String apiKey;
    private final String apiUrl;
    private final String model;
    private final HttpClient httpClient;

    public ExternalAIProvider() {
        Properties localProps = loadLocalProperties();
        String envKey = System.getenv("AI_API_KEY");
        String propKey = localProps.getProperty("ai.api.key", "");
        this.apiKey = (envKey != null && !envKey.trim().isEmpty()) ? envKey.trim() : propKey.trim();

        String envUrl = System.getenv("AI_API_URL");
        String propUrl = localProps.getProperty("ai.api.url", "");
        this.apiUrl = (envUrl != null && !envUrl.trim().isEmpty()) ? envUrl.trim()
                : (!propUrl.trim().isEmpty() ? propUrl.trim() : DEFAULT_API_URL);

        String envModel = System.getenv("AI_MODEL");
        String propModel = localProps.getProperty("ai.model", "");
        this.model = (envModel != null && !envModel.trim().isEmpty()) ? envModel.trim()
                : (!propModel.trim().isEmpty() ? propModel.trim() : DEFAULT_MODEL);

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty();
    }

    @Override
    public String getEngineMode() {
        return isConfigured() ? "EXTERNAL_AI" : fallbackEngine.getEngineMode();
    }

    @Override
    public List<Question> generateQuestions(String jobRole, List<String> skills, String difficulty,
                                            int count, List<Question> existingBank) {
        // Prioritize existing MySQL question bank + LocalAIEngine synthesis for guaranteed schema & keyword alignment
        return fallbackEngine.generateQuestions(jobRole, skills, difficulty, count, existingBank);
    }

    @Override
    public AIInterviewAnswer evaluateAnswer(Question question, String jobRole, String candidateAnswer) {
        if (!isConfigured() || candidateAnswer == null || candidateAnswer.trim().isEmpty()) {
            return fallbackEngine.evaluateAnswer(question, jobRole, candidateAnswer);
        }

        try {
            String prompt = String.format(
                    "Evaluate this candidate answer for role '%s'. Question: %s. Expected concepts: %s. Candidate Answer: %s. " +
                    "Reply strictly in format: SCORE:<0-100>|STRENGTH:<1 sentence>|WEAKNESS:<1 sentence>|FEEDBACK:<2 sentences>",
                    jobRole, question.getQuestionText(),
                    question.getExpectedKeywords() != null ? question.getExpectedKeywords() : "general accuracy",
                    candidateAnswer
            );

            String payload = "{\"model\":\"" + escapeJson(model) + "\",\"messages\":[{\"role\":\"user\",\"content\":\""
                    + escapeJson(prompt) + "\"}],\"temperature\":0.2}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                AIInterviewAnswer parsed = parseExternalEvaluation(question, candidateAnswer, response.body());
                if (parsed != null) {
                    return parsed;
                }
            }
        } catch (Exception ignored) {
            // Safe fallback to local evaluation if API is unreachable or rate-limited
        }
        return fallbackEngine.evaluateAnswer(question, jobRole, candidateAnswer);
    }

    @Override
    public void generateSessionSummary(AIInterviewSession session) {
        fallbackEngine.generateSessionSummary(session);
    }

    private AIInterviewAnswer parseExternalEvaluation(Question question, String answer, String rawJson) {
        Matcher scoreMatcher = Pattern.compile("SCORE:\\s*(\\d+(?:\\.\\d+)?)").matcher(rawJson);
        if (!scoreMatcher.find()) {
            return null;
        }
        double score = Math.min(100.0, Math.max(0.0, Double.parseDouble(scoreMatcher.group(1))));
        String strength = extractSegment(rawJson, "STRENGTH:", "WEAKNESS:", "Relevant technical points addressed.");
        String weakness = extractSegment(rawJson, "WEAKNESS:", "FEEDBACK:", "Expand with concrete examples.");
        String feedback = extractSegment(rawJson, "FEEDBACK:", "\"", "Evaluated by External AI.");

        String skillTag = (question.getSubject() != null && !"General".equalsIgnoreCase(question.getSubject()))
                ? question.getSubject() : question.getSpecialization();

        return new AIInterviewAnswer(question.getQuestionId(), question.getQuestionText(),
                skillTag, answer, score, feedback, strength, weakness);
    }

    private String extractSegment(String text, String startToken, String endToken, String defaultVal) {
        int start = text.indexOf(startToken);
        if (start < 0) return defaultVal;
        start += startToken.length();
        int end = text.indexOf(endToken, start);
        if (end < 0) end = Math.min(text.length(), start + 220);
        String val = text.substring(start, end).replace("\\n", " ").replace("|", "").trim();
        return val.isEmpty() ? defaultVal : val;
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " ")
                .replace("\r", " ");
    }

    private Properties loadLocalProperties() {
        Properties props = new Properties();
        String[] paths = {"src/main/resources/database.properties", "database.properties"};
        for (String p : paths) {
            try (InputStream in = new FileInputStream(p)) {
                props.load(in);
                break;
            } catch (IOException ignored) {}
        }
        return props;
    }
}
