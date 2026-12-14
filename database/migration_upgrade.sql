-- ====================================================================
-- InterviewHub: Non-Destructive Database Upgrade Script
-- Upgrades an existing interviewhub_db instance for:
--   1. Mock Interview Mode (questions extensions, mock_interviews, mock_interview_answers)
--   2. Skill Gap Analysis & Enhanced Interview Feedback Tracking
-- Safe to run multiple times without wiping existing user or interview data.
-- ====================================================================

USE interviewhub_db;

-- 1. Safely add subject, expected_keywords, and sample_answer columns to questions if missing
SET @db_name = DATABASE();

SET @col_subject = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'questions' AND COLUMN_NAME = 'subject'
);
SET @sql_subject = IF(@col_subject = 0,
    'ALTER TABLE questions ADD COLUMN subject VARCHAR(100) NOT NULL DEFAULT ''General'' AFTER specialization, ADD INDEX idx_question_subject (subject)',
    'SELECT ''Column subject already exists'' AS info');
PREPARE stmt1 FROM @sql_subject;
EXECUTE stmt1;
DEALLOCATE PREPARE stmt1;

SET @col_kw = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'questions' AND COLUMN_NAME = 'expected_keywords'
);
SET @sql_kw = IF(@col_kw = 0,
    'ALTER TABLE questions ADD COLUMN expected_keywords TEXT NULL AFTER subject',
    --select statement--
    'SELECT ''Column expected_keywords already exists'' AS info');
PREPARE stmt2 FROM @sql_kw;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

SET @col_ans = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'questions' AND COLUMN_NAME = 'sample_answer'
);
SET @sql_ans = IF(@col_ans = 0,
    'ALTER TABLE questions ADD COLUMN sample_answer TEXT NULL AFTER expected_keywords',
    'SELECT ''Column sample_answer already exists'' AS info');
PREPARE stmt3 FROM @sql_ans;
EXECUTE stmt3;
DEALLOCATE PREPARE stmt3;

SET @col_role = (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = @db_name AND TABLE_NAME = 'questions' AND COLUMN_NAME = 'job_role'
);
SET @sql_role = IF(@col_role = 0,
    'ALTER TABLE questions ADD COLUMN job_role VARCHAR(100) NOT NULL DEFAULT ''Software Engineer'' AFTER subject, ADD INDEX idx_question_job_role (job_role)',
    'SELECT ''Column job_role already exists'' AS info');
PREPARE stmt4 FROM @sql_role;
EXECUTE stmt4;
DEALLOCATE PREPARE stmt4;

-- 2. Create Mock Interviews tables
CREATE TABLE IF NOT EXISTS mock_interviews (
    mock_interview_id INT AUTO_INCREMENT PRIMARY KEY,
    candidate_id INT NOT NULL,
    subject VARCHAR(100) NOT NULL,
    difficulty ENUM('ALL', 'EASY', 'MEDIUM', 'HARD') NOT NULL DEFAULT 'ALL',
    total_questions INT NOT NULL CHECK (total_questions > 0),
    overall_score DECIMAL(5, 2) NULL CHECK (overall_score IS NULL OR (overall_score >= 0.00 AND overall_score <= 100.00)),
    status ENUM('IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'IN_PROGRESS',
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    CONSTRAINT fk_mock_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id) ON DELETE CASCADE,
    INDEX idx_mock_candidate (candidate_id),
    INDEX idx_mock_subject (subject)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mock_interview_answers (
    answer_id INT AUTO_INCREMENT PRIMARY KEY,
    mock_interview_id INT NOT NULL,
    question_id INT NOT NULL,
    candidate_answer TEXT NOT NULL,
    score_awarded DECIMAL(5, 2) NOT NULL CHECK (score_awarded >= 0.00 AND score_awarded <= 100.00),
    evaluation_notes VARCHAR(500) NULL,
    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mock_ans_session FOREIGN KEY (mock_interview_id) REFERENCES mock_interviews(mock_interview_id) ON DELETE CASCADE,
    CONSTRAINT fk_mock_ans_question FOREIGN KEY (question_id) REFERENCES questions(question_id) ON DELETE CASCADE,
    INDEX idx_mock_ans_session (mock_interview_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS skill_analysis (
    analysis_id INT AUTO_INCREMENT PRIMARY KEY,
    candidate_id INT NOT NULL,
    skill_name VARCHAR(100) NOT NULL,
    average_score DECIMAL(5, 2) NOT NULL CHECK (average_score >= 0.00 AND average_score <= 100.00),
    first_score DECIMAL(5, 2) NOT NULL CHECK (first_score >= 0.00 AND first_score <= 100.00),
    latest_score DECIMAL(5, 2) NOT NULL CHECK (latest_score >= 0.00 AND latest_score <= 100.00),
    attempt_count INT NOT NULL DEFAULT 1 CHECK (attempt_count > 0),
    trend_delta DECIMAL(6, 2) NOT NULL DEFAULT 0.00,
    proficiency_level ENUM('STRONG', 'MODERATE', 'WEAK') NOT NULL,
    data_source VARCHAR(50) NOT NULL DEFAULT 'Live',
    recommendation_text VARCHAR(500) NULL,
    last_analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_skill_analysis_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id) ON DELETE CASCADE,
    CONSTRAINT uq_candidate_skill UNIQUE (candidate_id, skill_name),
    INDEX idx_skill_analysis_level (proficiency_level)
) ENGINE=InnoDB;

-- 3. Populate metadata on existing seeded questions (where not yet set)
UPDATE questions SET subject = 'Java',
    expected_keywords = 'hashCode,equals,bucket,array,linked list,tree,red-black,collision,load factor',
    sample_answer = 'HashMap stores key-value pairs in an array of buckets using hashCode() to compute the index. Collisions are resolved via chaining (LinkedList, converted to a balanced Red-Black tree in Java 8+ when bucket size exceeds TREEIFY_THRESHOLD=8) and equals() locates the exact key.'
WHERE question_id = 1 AND (expected_keywords IS NULL OR expected_keywords = '');

UPDATE questions SET subject = 'Java',
    expected_keywords = 'monitor,lock,scope,performance,this,class,critical section,concurrency',
    sample_answer = 'A synchronized method locks the entire method on the current object (or Class object if static), whereas a synchronized block locks only a specific critical section on a chosen monitor object, reducing lock contention and improving performance.'
WHERE question_id = 2 AND (expected_keywords IS NULL OR expected_keywords = '');

UPDATE questions SET subject = 'SQL',
    expected_keywords = 'atomicity,consistency,isolation,durability,rollback,commit,locks,mvcc',
    sample_answer = 'ACID stands for Atomicity (all-or-nothing via commit/rollback), Consistency (valid state transitions), Isolation (concurrent transactions do not interfere, enforced via locking/MVCC), and Durability (committed changes persist after crashes).'
WHERE question_id = 3 AND (expected_keywords IS NULL OR expected_keywords = '');

UPDATE questions SET subject = 'Java',
    expected_keywords = 'buffer,queue,wait,notifyAll,while,spurious wakeup,synchronized,monitor',
    sample_answer = 'Producer-Consumer coordinates threads sharing a bounded buffer. Threads call wait() inside a synchronized while-loop (never an if-statement) to guard against spurious wakeups and race conditions, and invoke notifyAll() after modifying queue state.'
WHERE question_id = 4 AND (expected_keywords IS NULL OR expected_keywords = '');

UPDATE questions SET subject = 'HR',
    expected_keywords = 'listen,communication,empathy,compromise,solution,teamwork,respect',
    sample_answer = 'Explain the context calmly using the STAR method: describe the disagreement objectively, how you actively listened to their perspective, found common technical or project goals, and reached a constructive resolution.'
WHERE question_id = 5 AND (expected_keywords IS NULL OR expected_keywords = '');

UPDATE questions SET subject = 'HR',
    expected_keywords = 'growth,skills,leadership,impact,learning,responsibility,architecture',
    sample_answer = 'Highlight steady technical growth, mentoring junior engineers, contributing to scalable architecture, and aligning personal learning milestones with the company engineering roadmap.'
WHERE question_id = 6 AND (expected_keywords IS NULL OR expected_keywords = '');

UPDATE questions SET subject = 'HR',
    expected_keywords = 'reproduce,logs,root cause,isolate,fix,test,prevent',
    sample_answer = 'Detail how you reproduced the bug reliably, inspected logs/stack traces, isolated the root cause using systematic debugging, applied a verified fix, and added regression tests.'
WHERE question_id = 7 AND (expected_keywords IS NULL OR expected_keywords = '');

-- 4. Add missing subject questions (OOP, SQL, DSA) if not already present
INSERT INTO questions (question_text, category, difficulty, specialization, subject, expected_keywords, sample_answer, created_by)
SELECT 'What is the difference between an abstract class and an interface in Java?', 'TECHNICAL', 'EASY', 'Object-Oriented Programming', 'OOP',
       'abstract,interface,constructor,multiple inheritance,default,fields,contract,extends,implements',
       'An abstract class can have state (instance fields), constructors, and concrete methods, and supports single inheritance (extends). An interface defines a behavioral contract, supports multiple implementation (implements), and allows default/static methods.', 1
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE subject = 'OOP' AND question_text LIKE '%abstract class and an interface%');

INSERT INTO questions (question_text, category, difficulty, specialization, subject, expected_keywords, sample_answer, created_by)
SELECT 'Explain runtime polymorphism (method overriding) vs compile-time polymorphism (method overloading) with examples.', 'TECHNICAL', 'MEDIUM', 'Object-Oriented Programming', 'OOP',
       'overriding,overloading,inheritance,signature,dynamic dispatch,runtime,compile-time',
       'Method overloading resolves at compile time based on parameter lists within the same class. Method overriding occurs in subclasses with the exact same signature and is resolved at runtime via dynamic method dispatch.', 1
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE subject = 'OOP' AND question_text LIKE '%runtime polymorphism%');

INSERT INTO questions (question_text, category, difficulty, specialization, subject, expected_keywords, sample_answer, created_by)
SELECT 'How do Encapsulation and Abstraction differ in Object-Oriented Design?', 'TECHNICAL', 'EASY', 'Object-Oriented Programming', 'OOP',
       'private,getters,setters,hiding,implementation,interface,access,data protection',
       'Encapsulation bundles data and methods while restricting direct access using private fields and public getters/setters. Abstraction hides complex internal implementation details and exposes only essential behavior via abstract classes or interfaces.', 1
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE subject = 'OOP' AND question_text LIKE '%Encapsulation and Abstraction%');

INSERT INTO questions (question_text, category, difficulty, specialization, subject, expected_keywords, sample_answer, created_by)
SELECT 'Explain the difference between INNER JOIN, LEFT JOIN, and GROUP BY with HAVING in SQL.', 'TECHNICAL', 'MEDIUM', 'Relational Databases', 'SQL',
       'inner join,left join,null,aggregate,group by,having,where,filter',
       'INNER JOIN returns matching rows from both tables; LEFT JOIN returns all left rows plus NULLs for unmatched right rows. WHERE filters rows before grouping, whereas HAVING filters aggregated groups after GROUP BY.', 1
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE subject = 'SQL' AND question_text LIKE '%INNER JOIN, LEFT JOIN%');

INSERT INTO questions (question_text, category, difficulty, specialization, subject, expected_keywords, sample_answer, created_by)
SELECT 'What are database indexes (B-Tree) and when can excessive indexing hurt write performance?', 'TECHNICAL', 'HARD', 'Query Optimization', 'SQL',
       'b-tree,lookup,select,insert,update,delete,overhead,storage,cardinality',
       'A B-Tree index speeds up SELECT lookups and WHERE/JOIN clauses by avoiding full table scans, at the cost of extra disk space and slower INSERT/UPDATE/DELETE operations since every index must be updated on writes.', 1
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE subject = 'SQL' AND question_text LIKE '%database indexes%');

INSERT INTO questions (question_text, category, difficulty, specialization, subject, expected_keywords, sample_answer, created_by)
SELECT 'Compare ArrayList and LinkedList in Java in terms of memory layout and time complexity.', 'TECHNICAL', 'EASY', 'Data Structures', 'DSA',
       'array,node,pointer,O(1),O(n),random access,insertion,memory',
       'ArrayList uses a dynamic contiguous array providing O(1) random access by index and better cache locality, while LinkedList uses doubly-linked nodes with O(1) head/tail insertions but O(n) indexed lookup and extra pointer memory.', 1
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE subject = 'DSA' AND question_text LIKE '%Compare ArrayList and LinkedList%');

INSERT INTO questions (question_text, category, difficulty, specialization, subject, expected_keywords, sample_answer, created_by)
SELECT 'How do Breadth-First Search (BFS) and Depth-First Search (DFS) differ, and what data structures do they use?', 'TECHNICAL', 'MEDIUM', 'Graphs & Trees', 'DSA',
       'queue,stack,recursion,shortest path,level order,visited,complexity',
       'BFS explores level by level using a Queue and finds shortest paths in unweighted graphs. DFS explores as deep as possible before backtracking using a Stack or recursion; both run in O(V + E) time with a visited set.', 1
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE subject = 'DSA' AND question_text LIKE '%Breadth-First Search%');

INSERT INTO questions (question_text, category, difficulty, specialization, subject, expected_keywords, sample_answer, created_by)
SELECT 'Explain how to detect a cycle in a singly linked list in O(1) extra space.', 'TECHNICAL', 'MEDIUM', 'Linked Lists', 'DSA',
       'floyd,tortoise,hare,slow,fast,pointer,O(1),meet',
       'Use Floyd cycle detection (Tortoise and Hare): move a slow pointer by 1 step and a fast pointer by 2 steps. If there is a cycle, they will eventually meet inside the loop in O(n) time and O(1) space.', 1
WHERE NOT EXISTS (SELECT 1 FROM questions WHERE subject = 'DSA' AND question_text LIKE '%detect a cycle%');

-- 5. Non-destructively seed demonstration mock interview attempts if mock_interviews is empty
SET @mock_cnt = (SELECT COUNT(*) FROM mock_interviews);

INSERT INTO mock_interviews (candidate_id, subject, difficulty, total_questions, overall_score, status, started_at, completed_at)
SELECT 1, 'Java', 'ALL', 3, 86.67, 'COMPLETED', '2025-02-10 10:00:00', '2025-02-10 10:15:00'
WHERE @mock_cnt = 0 AND EXISTS (SELECT 1 FROM candidates WHERE candidate_id = 1);

INSERT INTO mock_interviews (candidate_id, subject, difficulty, total_questions, overall_score, status, started_at, completed_at)
SELECT 1, 'SQL', 'ALL', 3, 45.00, 'COMPLETED', '2025-02-12 14:00:00', '2025-02-12 14:12:00'
WHERE @mock_cnt = 0 AND EXISTS (SELECT 1 FROM candidates WHERE candidate_id = 1);

INSERT INTO mock_interviews (candidate_id, subject, difficulty, total_questions, overall_score, status, started_at, completed_at)
SELECT 1, 'DSA', 'ALL', 3, 52.00, 'COMPLETED', '2025-02-14 16:00:00', '2025-02-14 16:18:00'
WHERE @mock_cnt = 0 AND EXISTS (SELECT 1 FROM candidates WHERE candidate_id = 1);

INSERT INTO mock_interviews (candidate_id, subject, difficulty, total_questions, overall_score, status, started_at, completed_at)
SELECT 3, 'OOP', 'ALL', 3, 78.00, 'COMPLETED', '2025-02-16 11:00:00', '2025-02-16 11:14:00'
WHERE @mock_cnt = 0 AND EXISTS (SELECT 1 FROM candidates WHERE candidate_id = 3);

-- Seed mock answers matching the newly inserted mock sessions when mock_interview_answers is empty
SET @mock_ans_cnt = (SELECT COUNT(*) FROM mock_interview_answers);

INSERT INTO mock_interview_answers (mock_interview_id, question_id, candidate_answer, score_awarded, evaluation_notes)
SELECT m.mock_interview_id, q.question_id,
       'HashMap computes hashCode to map keys into array buckets and resolves collisions using a linked list or red-black tree with equals.',
       90.00, 'Strong coverage of core keywords (hashCode, bucket, collision, tree, equals).'
FROM mock_interviews m
JOIN questions q ON q.subject = 'Java' AND q.question_text LIKE '%HashMap%'
WHERE @mock_ans_cnt = 0 AND m.candidate_id = 1 AND m.subject = 'Java'
LIMIT 1;

INSERT INTO mock_interview_answers (mock_interview_id, question_id, candidate_answer, score_awarded, evaluation_notes)
SELECT m.mock_interview_id, q.question_id,
       'ACID stands for Atomicity, Consistency, Isolation, Durability.',
       45.00, 'Partial coverage: missed commit/rollback, locks, and MVCC isolation details.'
FROM mock_interviews m
JOIN questions q ON q.subject = 'SQL' AND q.question_text LIKE '%ACID%'
WHERE @mock_ans_cnt = 0 AND m.candidate_id = 1 AND m.subject = 'SQL'
LIMIT 1;

INSERT INTO mock_interview_answers (mock_interview_id, question_id, candidate_answer, score_awarded, evaluation_notes)
SELECT m.mock_interview_id, q.question_id,
       'ArrayList uses an array with O(1) access and LinkedList uses nodes.',
       52.00, 'Partial coverage: missed O(n) lookup, insertion comparison, and memory pointers.'
FROM mock_interviews m
JOIN questions q ON q.subject = 'DSA' AND q.question_text LIKE '%ArrayList%'
WHERE @mock_ans_cnt = 0 AND m.candidate_id = 1 AND m.subject = 'DSA'
LIMIT 1;

INSERT INTO mock_interview_answers (mock_interview_id, question_id, candidate_answer, score_awarded, evaluation_notes)
SELECT m.mock_interview_id, q.question_id,
       'Abstract class can have constructors and fields while interface defines a contract and supports multiple inheritance.',
       78.00, 'Solid explanation of contract, fields, constructors, and multiple inheritance.'
FROM mock_interviews m
JOIN questions q ON q.subject = 'OOP' AND q.question_text LIKE '%abstract class%'
WHERE @mock_ans_cnt = 0 AND m.candidate_id = 3 AND m.subject = 'OOP'
LIMIT 1;

-- 6. Seed demonstration skill_analysis rows if empty
INSERT IGNORE INTO skill_analysis (candidate_id, skill_name, average_score, first_score, latest_score, attempt_count, trend_delta, proficiency_level, data_source, recommendation_text)
SELECT 1, 'Java', 86.67, 86.67, 86.67, 1, 0.00, 'STRONG', 'Mock', 'Strong mastery in Java; challenge yourself with HARD concurrency mock sessions.'
WHERE EXISTS (SELECT 1 FROM candidates WHERE candidate_id = 1);

INSERT IGNORE INTO skill_analysis (candidate_id, skill_name, average_score, first_score, latest_score, attempt_count, trend_delta, proficiency_level, data_source, recommendation_text)
SELECT 1, 'SQL', 45.00, 45.00, 45.00, 1, 0.00, 'WEAK', 'Mock', 'PRIORITY FOCUS [SQL - 45.0%]: Practice ACID properties, JOINs, GROUP BY, and B-Tree indexing.'
WHERE EXISTS (SELECT 1 FROM candidates WHERE candidate_id = 1);

INSERT IGNORE INTO skill_analysis (candidate_id, skill_name, average_score, first_score, latest_score, attempt_count, trend_delta, proficiency_level, data_source, recommendation_text)
SELECT 1, 'DSA', 52.00, 52.00, 52.00, 1, 0.00, 'WEAK', 'Mock', 'PRIORITY FOCUS [DSA - 52.0%]: Practice BFS/DFS, cycle detection, and complexity analysis.'
WHERE EXISTS (SELECT 1 FROM candidates WHERE candidate_id = 1);

INSERT IGNORE INTO skill_analysis (candidate_id, skill_name, average_score, first_score, latest_score, attempt_count, trend_delta, proficiency_level, data_source, recommendation_text)
SELECT 3, 'OOP', 78.00, 78.00, 78.00, 1, 0.00, 'STRONG', 'Mock', 'Strong foundation in abstraction, inheritance, and polymorphism.'
WHERE EXISTS (SELECT 1 FROM candidates WHERE candidate_id = 3);

-- 7. Create AI Interviewer tables (non-destructive migration)
CREATE TABLE IF NOT EXISTS ai_interview_sessions (
    session_id INT AUTO_INCREMENT PRIMARY KEY,
    candidate_id INT NOT NULL,
    job_role VARCHAR(100) NOT NULL,
    target_skills VARCHAR(255) NOT NULL,
    difficulty ENUM('ALL', 'EASY', 'MEDIUM', 'HARD') NOT NULL DEFAULT 'MEDIUM',
    total_questions INT NOT NULL CHECK (total_questions > 0),
    overall_score DECIMAL(5, 2) NULL CHECK (overall_score IS NULL OR (overall_score >= 0.00 AND overall_score <= 100.00)),
    strengths_summary TEXT NULL,
    weaknesses_summary TEXT NULL,
    detailed_feedback TEXT NULL,
    evaluation_mode VARCHAR(30) NOT NULL DEFAULT 'LOCAL_AI',
    status ENUM('IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'IN_PROGRESS',
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    CONSTRAINT fk_ai_session_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id) ON DELETE CASCADE,
    INDEX idx_ai_session_candidate (candidate_id),
    INDEX idx_ai_session_role (job_role)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ai_interview_answers (
    answer_id INT AUTO_INCREMENT PRIMARY KEY,
    session_id INT NOT NULL,
    question_id INT NOT NULL,
    skill_tag VARCHAR(100) NOT NULL,
    candidate_answer TEXT NOT NULL,
    score_awarded DECIMAL(5, 2) NOT NULL CHECK (score_awarded >= 0.00 AND score_awarded <= 100.00),
    ai_feedback TEXT NULL,
    strength_point VARCHAR(300) NULL,
    weakness_point VARCHAR(300) NULL,
    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ai_ans_session FOREIGN KEY (session_id) REFERENCES ai_interview_sessions(session_id) ON DELETE CASCADE,
    CONSTRAINT fk_ai_ans_question FOREIGN KEY (question_id) REFERENCES questions(question_id) ON DELETE CASCADE,
    INDEX idx_ai_ans_session (session_id),
    INDEX idx_ai_ans_skill (skill_tag)
) ENGINE=InnoDB;

-- Tag questions with target job roles
UPDATE questions SET job_role = 'Backend Developer' WHERE subject IN ('Java', 'SQL') AND job_role = 'Software Engineer';
UPDATE questions SET job_role = 'All Roles' WHERE subject = 'HR' AND job_role = 'Software Engineer';

-- Refresh expired sample placement drive deadlines so candidates can apply during demos
UPDATE placement_drives SET drive_name = 'Google Summer SWE Drive 2027', application_deadline = '2027-06-30' WHERE drive_id = 1 AND application_deadline < CURDATE();
UPDATE placement_drives SET application_deadline = '2027-05-31' WHERE drive_id = 2 AND application_deadline < CURDATE();
UPDATE placement_drives SET application_deadline = '2027-07-15' WHERE drive_id = 3 AND application_deadline < CURDATE();
UPDATE placement_drives SET application_deadline = '2027-08-01' WHERE drive_id = 4 AND application_deadline < CURDATE();

-- Seed sample AI interview session if ai_interview_sessions is empty
SET @ai_cnt = (SELECT COUNT(*) FROM ai_interview_sessions);

INSERT INTO ai_interview_sessions
(candidate_id, job_role, target_skills, difficulty, total_questions, overall_score, strengths_summary, weaknesses_summary, detailed_feedback, evaluation_mode, status, started_at, completed_at)
SELECT 1, 'Backend Developer', 'Java, SQL', 'MEDIUM', 3, 74.33,
       'Strong grasp of Java HashMap internals and concurrency monitors.',
       'Needs deeper coverage of SQL isolation mechanisms (MVCC, locks).',
       'Candidate demonstrated solid Java fundamentals (88/100) with SQL isolation identified as the primary improvement focus (47/100).',
       'LOCAL_AI', 'COMPLETED', '2025-03-01 10:00:00', '2025-03-01 10:18:00'
WHERE @ai_cnt = 0 AND EXISTS (SELECT 1 FROM candidates WHERE candidate_id = 1);

SET @ai_ans_cnt = (SELECT COUNT(*) FROM ai_interview_answers);

INSERT INTO ai_interview_answers (session_id, question_id, skill_tag, candidate_answer, score_awarded, ai_feedback, strength_point, weakness_point)
SELECT s.session_id, q.question_id, 'Java',
       'HashMap computes hashCode to map keys into array buckets and handles collisions via linked list or red-black tree with equals.',
       90.00, 'AI Evaluation: Strong coverage of HashMap internals and collision handling.',
       'Accurate explanation of bucket indexing and treeification.', 'Could mention load factor (0.75).'
FROM ai_interview_sessions s
JOIN questions q ON q.subject = 'Java' AND q.question_text LIKE '%HashMap%'
WHERE @ai_ans_cnt = 0 AND s.candidate_id = 1 AND s.job_role = 'Backend Developer'
LIMIT 1;

INSERT INTO ai_interview_answers (session_id, question_id, skill_tag, candidate_answer, score_awarded, ai_feedback, strength_point, weakness_point)
SELECT s.session_id, q.question_id, 'SQL',
       'ACID means Atomicity, Consistency, Isolation, Durability.',
       47.00, 'AI Evaluation: Named ACID terms correctly; missed MVCC, locking, and rollback details.',
       'Recalled all four ACID acronyms.', 'Missing commit/rollback and lock/MVCC isolation mechanisms.'
FROM ai_interview_sessions s
JOIN questions q ON q.subject = 'SQL' AND q.question_text LIKE '%ACID%'
WHERE @ai_ans_cnt = 0 AND s.candidate_id = 1 AND s.job_role = 'Backend Developer'
LIMIT 1;


