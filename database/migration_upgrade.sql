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
