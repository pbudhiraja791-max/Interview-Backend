package com.interviewhub.service;

import com.interviewhub.interfaces.AIInterviewEngine;
import com.interviewhub.model.AIInterviewAnswer;
import com.interviewhub.model.AIInterviewSession;
import com.interviewhub.model.Question;

import java.util.*;

/**
 * LocalAIEngine (implements AIInterviewEngine)
 * Zero-dependency Core Java AI Interviewer engine that generates role- and skill-specific
 * questions, evaluates candidate responses using multi-factor rubric analysis,
 * detects per-answer strengths & weaknesses, and synthesizes detailed feedback.
 */
public class LocalAIEngine implements AIInterviewEngine {

    private static final String[] REASONING_MARKERS = {
        "because", "therefore", "whereas", "however", "example", "trade-off", "tradeoff",
        "advantage", "disadvantage", "complexity", "o(", "performance", "scalability",
        "thread", "index", "transaction", "memory", "runtime", "compile", "contract"
    };

    @Override
    public String getEngineMode() {
        return "LOCAL_AI";
    }

    @Override
    public List<Question> generateQuestions(String jobRole, List<String> skills, String difficulty,
                                            int count, List<Question> existingBank) {
        String targetRole = (jobRole != null && !jobRole.trim().isEmpty()) ? jobRole.trim() : "Software Engineer";
        List<String> targetSkills = normalizeSkills(skills);
        String targetDiff = (difficulty != null && !difficulty.trim().isEmpty()) ? difficulty.trim().toUpperCase() : "ALL";
        int limit = count > 0 ? count : 4;

        List<Question> pool = existingBank != null ? existingBank : Collections.emptyList();
        List<Question> ranked = new ArrayList<>();
        Set<Integer> usedIds = new HashSet<>();

        // Tier 1 & 2: Round-robin across requested skills so all selected skills are represented evenly
        List<Question> shuffledPool = new ArrayList<>(pool);
        Collections.shuffle(shuffledPool);

        if (!targetSkills.isEmpty()) {
            boolean addedInRound = true;
            while (ranked.size() < limit && addedInRound) {
                addedInRound = false;
                for (String skill : targetSkills) {
                    if (ranked.size() >= limit) break;
                    Question pick = findMatchForSkill(shuffledPool, skill, targetRole, targetDiff, usedIds, true);
                    if (pick == null) {
                        pick = findMatchForSkill(shuffledPool, skill, targetRole, targetDiff, usedIds, false);
                    }
                    if (pick != null && usedIds.add(pick.getQuestionId())) {
                        ranked.add(pick);
                        addedInRound = true;
                    }
                }
            }
        }

        // Tier 3: Matches job role even if skill tag differs
        for (Question q : shuffledPool) {
            if (ranked.size() >= limit) break;
            if (!matchesDifficulty(q, targetDiff)) continue;
            if (matchesRole(q, targetRole) && usedIds.add(q.getQuestionId())) {
                ranked.add(q);
            }
        }

        List<Question> selected = new ArrayList<>(ranked.subList(0, Math.min(limit, ranked.size())));

        // Tier 4: Dynamically synthesize AI questions for uncovered skills/roles (questionId = 0 -> persisted to DB)
        int skillIndex = 0;
        while (selected.size() < limit) {
            String skill = targetSkills.isEmpty() ? "System Design" : targetSkills.get(skillIndex % targetSkills.size());
            String synthDiff = "ALL".equals(targetDiff) ? "MEDIUM" : targetDiff;
            Question synthetic = synthesizeRoleSkillQuestion(targetRole, skill, synthDiff, selected.size() + 1);
            boolean duplicatePrompt = false;
            for (Question existing : selected) {
                if (existing.getQuestionText().equalsIgnoreCase(synthetic.getQuestionText())) {
                    duplicatePrompt = true;
                    break;
                }
            }
            if (!duplicatePrompt) {
                selected.add(synthetic);
            } else {
                // Fallback behavioral/architecture scenario if same skill repeats
                selected.add(synthesizeRoleSkillQuestion(targetRole, "Architecture & Problem Solving", synthDiff, selected.size() + 1));
            }
            skillIndex++;
            if (skillIndex > limit * 2) break;
        }

        return selected;
    }

    @Override
    public AIInterviewAnswer evaluateAnswer(Question question, String jobRole, String candidateAnswer) {
        if (question == null) {
            throw new IllegalArgumentException("Question cannot be null.");
        }

        String skillTag = (question.getSubject() != null && !"General".equalsIgnoreCase(question.getSubject()))
                ? question.getSubject()
                : (question.getSpecialization() != null ? question.getSpecialization() : "Technical");

        String answer = candidateAnswer == null ? "" : candidateAnswer.trim();
        if (answer.isEmpty()) {
            return new AIInterviewAnswer(
                    question.getQuestionId(),
                    question.getQuestionText(),
                    skillTag,
                    "",
                    0.0,
                    "No response provided. Attempt to structure an answer with definitions, examples, and trade-offs.",
                    "None recorded (question skipped).",
                    "Missing technical explanation for " + skillTag + "."
            );
        }

        String lower = answer.toLowerCase();
        String[] words = answer.split("\\s+");
        int wordCount = words.length;

        // 1. Technical Concept / Keyword Coverage (up to 60 pts)
        List<String> matchedKeywords = new ArrayList<>();
        List<String> missedKeywords = new ArrayList<>();
        double conceptScore;

        String rawKeywords = question.getExpectedKeywords();
        if (rawKeywords != null && !rawKeywords.trim().isEmpty()) {
            for (String token : rawKeywords.split(",")) {
                String kw = token.trim();
                if (kw.isEmpty()) continue;
                if (lower.contains(kw.toLowerCase())) {
                    matchedKeywords.add(kw);
                } else {
                    missedKeywords.add(kw);
                }
            }
            int total = matchedKeywords.size() + missedKeywords.size();
            double denom = Math.max(1.0, Math.min(total, 5.0));
            conceptScore = Math.min(60.0, (matchedKeywords.size() / denom) * 60.0);
        } else {
            conceptScore = wordCount >= 25 ? 48.0 : (wordCount >= 12 ? 36.0 : 20.0);
        }

        // 2. Reasoning & Technical Depth (up to 25 pts)
        int reasoningHits = 0;
        for (String marker : REASONING_MARKERS) {
            if (lower.contains(marker)) {
                reasoningHits++;
            }
        }
        double depthScore = 0.0;
        if (wordCount >= 30) depthScore += 15.0;
        else if (wordCount >= 16) depthScore += 11.0;
        else if (wordCount >= 7) depthScore += 6.0;
        else depthScore += 2.0;
        depthScore += Math.min(10.0, reasoningHits * 3.5);

        // 3. Clarity & Role Context Alignment (up to 15 pts)
        double clarityScore = 0.0;
        if (answer.length() >= 40) clarityScore += 8.0;
        else if (answer.length() >= 15) clarityScore += 4.0;
        if (lower.contains(skillTag.toLowerCase()) || containsRoleTerms(lower, jobRole)) {
            clarityScore += 7.0;
        } else if (wordCount >= 12) {
            clarityScore += 4.0;
        }

        double totalScore = Math.min(100.0, Math.round((conceptScore + depthScore + clarityScore) * 100.0) / 100.0);

        String strengthPoint;
        if (!matchedKeywords.isEmpty()) {
            strengthPoint = "Covered key concepts: " + String.join(", ", matchedKeywords.subList(0, Math.min(4, matchedKeywords.size()))) + ".";
        } else if (wordCount >= 15) {
            strengthPoint = "Provided a structured explanation with reasonable length.";
        } else {
            strengthPoint = "Attempted response in " + skillTag + ".";
        }

        String weaknessPoint;
        if (!missedKeywords.isEmpty() && totalScore < 85.0) {
            weaknessPoint = "Missed or under-explained: " + String.join(", ", missedKeywords.subList(0, Math.min(3, missedKeywords.size()))) + ".";
        } else if (wordCount < 15) {
            weaknessPoint = "Response is too brief; include real-world trade-offs or complexity details.";
        } else {
            weaknessPoint = "None major — could enrich further with production edge cases.";
        }

        StringBuilder fb = new StringBuilder();
        if (totalScore >= 80.0) {
            fb.append("Strong AI assessment for ").append(jobRole).append(". ");
        } else if (totalScore >= 60.0) {
            fb.append("Satisfactory response with room for deeper precision. ");
        } else {
            fb.append("Needs improvement in core ").append(skillTag).append(" concepts. ");
        }
        fb.append(strengthPoint);
        if (totalScore < 85.0) {
            fb.append(" Focus next on: ").append(weaknessPoint);
        }

        return new AIInterviewAnswer(
                question.getQuestionId(),
                question.getQuestionText(),
                skillTag,
                answer,
                totalScore,
                fb.toString(),
                strengthPoint,
                weaknessPoint
        );
    }

    @Override
    public void generateSessionSummary(AIInterviewSession session) {
        List<AIInterviewAnswer> answers = session.getAnswers();
        if (answers == null || answers.isEmpty()) {
            session.setOverallScore(0.0);
            session.setStrengthsSummary("No answers recorded.");
            session.setWeaknessesSummary("Complete all interview questions to receive skill insights.");
            session.setDetailedFeedback("Session ended without evaluated answers.");
            return;
        }

        double total = 0.0;
        Map<String, List<Double>> skillScores = new LinkedHashMap<>();
        for (AIInterviewAnswer ans : answers) {
            total += ans.getScoreAwarded();
            String skill = ans.getSkillTag() != null ? ans.getSkillTag() : "General";
            skillScores.computeIfAbsent(skill, k -> new ArrayList<>()).add(ans.getScoreAwarded());
        }

        double overall = Math.round((total / answers.size()) * 100.0) / 100.0;
        session.setOverallScore(overall);

        List<String> strongSkills = new ArrayList<>();
        List<String> weakSkills = new ArrayList<>();
        for (Map.Entry<String, List<Double>> entry : skillScores.entrySet()) {
            double avg = entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            if (avg >= 75.0) {
                strongSkills.add(String.format("%s (%.1f%%)", entry.getKey(), avg));
            } else if (avg < 65.0) {
                weakSkills.add(String.format("%s (%.1f%%)", entry.getKey(), avg));
            }
        }

        String strengths = strongSkills.isEmpty()
                ? "Demonstrated foundational effort across " + session.getTargetSkills() + "."
                : "Strong performance in: " + String.join(", ", strongSkills) + ".";
        String weaknesses = weakSkills.isEmpty()
                ? "No major weak areas detected; refine edge-case and scalability explanations."
                : "Priority improvement areas: " + String.join(", ", weakSkills) + ".";

        String readiness = overall >= 80.0 ? "Interview Ready"
                : overall >= 60.0 ? "Developing — Practice Weak Topics"
                : "Needs Intensive Revision";

        String detailed = String.format(
                "AI Interviewer Assessment for '%s' (%s): Achieved %.2f/100 [%s]. %s %s",
                session.getJobRole(), session.getTargetSkills(), overall, readiness, strengths, weaknesses
        );

        session.setStrengthsSummary(strengths);
        session.setWeaknessesSummary(weaknesses);
        session.setDetailedFeedback(detailed);
    }

    private Question synthesizeRoleSkillQuestion(String jobRole, String skill, String difficulty, int seq) {
        String text = String.format(
                "As a %s candidate, explain a core design principle or real-world problem you would solve using %s, including trade-offs and performance considerations (Scenario #%d).",
                jobRole, skill, seq
        );
        String keywords = skill.toLowerCase() + ",performance,complexity,design,trade-off,scalability,example";
        String sample = String.format(
                "Discuss a concrete %s architecture or debugging scenario for %s, explaining why you chose the approach, time/space or latency trade-offs, and failure handling.",
                skill, jobRole
        );
        Question q = new Question(0, text, "HR".equalsIgnoreCase(skill) ? "HR" : "TECHNICAL",
                difficulty, skill, skill, jobRole, keywords, sample, null);
        return q;
    }

    private List<String> normalizeSkills(List<String> skills) {
        List<String> clean = new ArrayList<>();
        if (skills != null) {
            for (String s : skills) {
                if (s != null && !s.trim().isEmpty()) {
                    clean.add(s.trim());
                }
            }
        }
        return clean;
    }

    private Question findMatchForSkill(List<Question> pool, String skill, String targetRole,
                                       String targetDiff, Set<Integer> usedIds, boolean requireRoleMatch) {
        List<String> singleSkill = Collections.singletonList(skill);
        for (Question q : pool) {
            if (usedIds.contains(q.getQuestionId())) continue;
            if (!matchesDifficulty(q, targetDiff)) continue;
            if (!matchesAnySkill(q, singleSkill)) continue;
            if (requireRoleMatch && !matchesRole(q, targetRole)) continue;
            return q;
        }
        return null;
    }

    private boolean matchesDifficulty(Question q, String targetDiff) {
        return "ALL".equalsIgnoreCase(targetDiff)
                || (q.getDifficulty() != null && q.getDifficulty().equalsIgnoreCase(targetDiff));
    }

    private boolean matchesAnySkill(Question q, List<String> skills) {
        if (skills.isEmpty()) return true;
        String subj = q.getSubject() != null ? q.getSubject().toLowerCase() : "";
        String spec = q.getSpecialization() != null ? q.getSpecialization().toLowerCase() : "";
        String txt = q.getQuestionText() != null ? q.getQuestionText().toLowerCase() : "";
        for (String s : skills) {
            String sk = s.toLowerCase();
            if (subj.equals(sk) || subj.contains(sk) || spec.contains(sk) || txt.contains(sk)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesRole(Question q, String targetRole) {
        String qr = q.getJobRole() != null ? q.getJobRole().toLowerCase() : "";
        String tr = targetRole.toLowerCase();
        return qr.equals("all roles") || qr.equals(tr) || qr.contains(tr) || tr.contains(qr);
    }

    private boolean containsRoleTerms(String lowerAnswer, String jobRole) {
        if (jobRole == null) return false;
        for (String part : jobRole.toLowerCase().split("\\s+")) {
            if (part.length() > 3 && lowerAnswer.contains(part)) {
                return true;
            }
        }
        return false;
    }
}
