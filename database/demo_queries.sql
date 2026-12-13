-- ====================================================================
-- InterviewHub: Presentation Demonstration SQL Queries
-- Open this script in MySQL Workbench to demonstrate every feature live.
-- ====================================================================

USE interviewhub_db;

-- 1. Show All Normalized Tables in InterviewHub
SHOW TABLES;

-- 2. Users, Candidates, and Interviewers Overview (1-to-1 Inheritance Mapping)
SELECT u.user_id, u.name, u.email, u.role, u.status,
       c.student_id, c.department, c.cgpa, c.specialization
FROM users u
JOIN candidates c ON u.user_id = c.user_id
ORDER BY c.candidate_id;

SELECT u.user_id, u.name, u.email,
       i.interviewer_id, i.organization, i.specialization, i.experience_years, i.expertise
FROM users u
JOIN interviewers i ON u.user_id = i.user_id
ORDER BY i.interviewer_id;

-- 3. Scheduled & Completed Interviews
SELECT inv.interview_id, cu.name AS candidate_name, iu.name AS interviewer_name,
       inv.interview_type, inv.interview_date, inv.interview_time,
       inv.interview_status, inv.overall_score
FROM interviews inv
JOIN candidates c ON inv.candidate_id = c.candidate_id
JOIN users cu ON c.user_id = cu.user_id
JOIN interviewers iv ON inv.interviewer_id = iv.interviewer_id
JOIN users iu ON iv.user_id = iu.user_id
ORDER BY inv.interview_date DESC, inv.interview_time DESC;

-- 4. Interview Feedback & Granular Skill Ratings
SELECT f.feedback_id, inv.interview_id, cu.name AS candidate_name,
       iu.name AS interviewer_name, f.overall_score, f.feedback_text,
       GROUP_CONCAT(CONCAT(ss.skill_name, ': ', ss.score) ORDER BY ss.skill_name SEPARATOR ' | ') AS skill_ratings
FROM interview_feedback f
JOIN interviews inv ON f.interview_id = inv.interview_id
JOIN candidates c ON inv.candidate_id = c.candidate_id
JOIN users cu ON c.user_id = cu.user_id
JOIN interviewers iv ON f.interviewer_id = iv.interviewer_id
JOIN users iu ON iv.user_id = iu.user_id
LEFT JOIN skill_scores ss ON f.feedback_id = ss.feedback_id
GROUP BY f.feedback_id, inv.interview_id, cu.name, iu.name, f.overall_score, f.feedback_text
ORDER BY f.submitted_at DESC;

-- 5. Question Bank Coverage by Subject & Difficulty
SELECT subject, category, difficulty, COUNT(*) AS question_count
FROM questions
GROUP BY subject, category, difficulty
ORDER BY subject, difficulty;

-- 6. Mock Interview Attempts & Per-Question Evaluation Results
SELECT m.mock_interview_id, u.name AS candidate_name, m.subject,
       m.difficulty, m.total_questions, m.overall_score, m.status, m.started_at
FROM mock_interviews m
JOIN candidates c ON m.candidate_id = c.candidate_id
JOIN users u ON c.user_id = u.user_id
ORDER BY m.started_at DESC;

SELECT ma.mock_interview_id, q.subject, q.question_text,
       ma.candidate_answer, ma.score_awarded, ma.evaluation_notes
FROM mock_interview_answers ma
JOIN questions q ON ma.question_id = q.question_id
ORDER BY ma.mock_interview_id, ma.answer_id;

-- 7. Skill Gap Analysis (Strong, Developing, and Weak Areas per Candidate)
SELECT u.name AS candidate_name, sa.skill_name, sa.average_score,
       sa.first_score, sa.latest_score, sa.attempt_count, sa.trend_delta,
       sa.proficiency_level, sa.data_source, sa.recommendation_text
FROM skill_analysis sa
JOIN candidates c ON sa.candidate_id = c.candidate_id
JOIN users u ON c.user_id = u.user_id
ORDER BY u.name, sa.average_score ASC;

-- 8. Analytical Summary: Weak / Priority Improvement Areas Across Candidates
SELECT u.name AS candidate_name, sa.skill_name, sa.average_score, sa.recommendation_text
FROM skill_analysis sa
JOIN candidates c ON sa.candidate_id = c.candidate_id
JOIN users u ON c.user_id = u.user_id
WHERE sa.proficiency_level IN ('WEAK', 'MODERATE')
ORDER BY sa.average_score ASC;

-- 9. AI Interviewer Sessions & Detailed Answer Evaluations
SELECT s.session_id, u.name AS candidate_name, s.job_role, s.target_skills,
       s.difficulty, s.total_questions, s.overall_score, s.evaluation_mode,
       s.strengths_summary, s.weaknesses_summary, s.started_at
FROM ai_interview_sessions s
JOIN candidates c ON s.candidate_id = c.candidate_id
JOIN users u ON c.user_id = u.user_id
ORDER BY s.started_at DESC;

SELECT a.session_id, q.question_text, a.skill_tag, a.score_awarded,
       a.strength_point, a.weakness_point, a.ai_feedback
FROM ai_interview_answers a
JOIN questions q ON a.question_id = q.question_id
ORDER BY a.session_id, a.answer_id;

-- 10. Candidate Progression & Average Interview Ranking
SELECT u.name AS candidate_name,
       COUNT(inv.interview_id) AS completed_interviews,
       ROUND(AVG(inv.overall_score), 2) AS avg_live_score,
       MAX(inv.overall_score) AS best_score
FROM candidates c
JOIN users u ON c.user_id = u.user_id
LEFT JOIN interviews inv ON c.candidate_id = inv.candidate_id AND inv.interview_status = 'COMPLETED'
GROUP BY c.candidate_id, u.name
ORDER BY avg_live_score DESC;
