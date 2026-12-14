-- ====================================================================
-- InterviewHub: Sample Data Seed Script
-- Populates Admin, Candidates, Interviewers, Questions, Companies, Drives,
-- Applications, Interviews, Feedback, and Skill Scores.
-- ====================================================================

USE interviewhub_db;

-- 1. Insert Users (Admin, Interviewers, Candidates)
-- Admin Password: Admin@123
INSERT INTO users (user_id, name, email, password_hash, password_salt, role, status) VALUES
(1, 'System Administrator', 'admin@interviewhub.com', '+5wtv982JTwtU0bD+IX/lXgiETiKQ3FiknO2wUqkt9M=', 'fNwhqhQT4+c4IWyhomcS3w==', 'ADMIN', 'ACTIVE');

-- Admin Account: Parth Budhiraja (Admin) | Email: parth.admin@interviewhub.com | Password: 123456
-- Admin Account: Parth Budhiraja (Admin) | Email: pbudhiraja131@gmail.com | Password: 654321
INSERT INTO users (user_id, name, email, password_hash, password_salt, role, status) VALUES
(10, 'Parth Budhiraja (Admin)', 'parth.admin@interviewhub.com', 'CqRw4lnjBtc8KZbw0HaMvgrJid3qig6YAur64NbCn+w=', 'mH3kPqL1xZ+9vW2nYsT8dA==', 'ADMIN', 'ACTIVE'),
(11, 'Parth Budhiraja (Admin)', 'pbudhiraja131@gmail.com', 'AINlvz3L24lSEg2ZmYQlzzBGD0WKIVFtzCwDjOn6GfU=', 'iJp8d08hESl1Qe5Kk0U3mQ==', 'ADMIN', 'ACTIVE');

-- Interviewers Password: Password@123
INSERT INTO users (user_id, name, email, password_hash, password_salt, role, status) VALUES
(2, 'Dr. Sarah Jenkins', 'sarah.swe@techcorp.com', 'DmT998AqIr0NmwNwn3GLOTvqCp9q5vH6anrJUZoQ55Y=', 'ko5IguSKFvRHpLdtYIKUQQ==', 'INTERVIEWER', 'ACTIVE'),
(3, 'David Miller', 'david.hr@globalhire.com', 'DmT998AqIr0NmwNwn3GLOTvqCp9q5vH6anrJUZoQ55Y=', 'ko5IguSKFvRHpLdtYIKUQQ==', 'INTERVIEWER', 'ACTIVE'),
(4, 'Priya Nair', 'priya.data@innovate.com', 'DmT998AqIr0NmwNwn3GLOTvqCp9q5vH6anrJUZoQ55Y=', 'ko5IguSKFvRHpLdtYIKUQQ==', 'INTERVIEWER', 'ACTIVE');

-- Candidates Password: Password@123 (Parth Budhiraja: 123456)
INSERT INTO users (user_id, name, email, password_hash, password_salt, role, status) VALUES
(5, 'Parth Budhiraja', 'pbudhiraja791@gmail.com', 'CqRw4lnjBtc8KZbw0HaMvgrJid3qig6YAur64NbCn+w=', 'mH3kPqL1xZ+9vW2nYsT8dA==', 'CANDIDATE', 'ACTIVE'),
(6, 'Ananya Patel', 'ananya.patel@college.edu', 'DmT998AqIr0NmwNwn3GLOTvqCp9q5vH6anrJUZoQ55Y=', 'ko5IguSKFvRHpLdtYIKUQQ==', 'CANDIDATE', 'ACTIVE'),
(7, 'Vikram Singh', 'vikram.singh@college.edu', 'DmT998AqIr0NmwNwn3GLOTvqCp9q5vH6anrJUZoQ55Y=', 'ko5IguSKFvRHpLdtYIKUQQ==', 'CANDIDATE', 'ACTIVE'),
(8, 'Neha Gupta', 'neha.gupta@college.edu', 'DmT998AqIr0NmwNwn3GLOTvqCp9q5vH6anrJUZoQ55Y=', 'ko5IguSKFvRHpLdtYIKUQQ==', 'CANDIDATE', 'ACTIVE'),
(9, 'Arjun Reddy', 'arjun.reddy@college.edu', 'DmT998AqIr0NmwNwn3GLOTvqCp9q5vH6anrJUZoQ55Y=', 'ko5IguSKFvRHpLdtYIKUQQ==', 'CANDIDATE', 'ACTIVE');

-- 2. Insert Candidates
INSERT INTO candidates (candidate_id, user_id, student_id, department, cgpa, graduation_year, specialization) VALUES
(1, 5, 'STU202401', 'Computer Science', 8.85, 2025, 'Software Engineering'),
(2, 6, 'STU202402', 'Information Technology', 9.10, 2025, 'Cloud Computing'),
(3, 7, 'STU202403', 'Computer Science', 7.45, 2025, 'Full Stack Development'),
(4, 8, 'STU202404', 'Electronics and Communication', 8.20, 2025, 'Embedded Systems'),
(5, 9, 'STU202405', 'Computer Science', 6.80, 2025, 'Cyber Security');

-- 3. Insert Interviewers
INSERT INTO interviewers (interviewer_id, user_id, expertise, experience_years, specialization, organization) VALUES
(1, 2, 'Core Java, Microservices, Distributed Systems, Algorithms', 10, 'Software Engineering', 'TechCorp Global'),
(2, 3, 'Behavioral Assessment, Leadership, Culture Fit, Communication', 8, 'Human Resources', 'GlobalHire Talent'),
(3, 4, 'Relational Databases, Data Structures, System Design', 6, 'Backend Systems', 'InnovateX Labs');

-- 4. Insert Companies
INSERT INTO companies (company_id, company_name, industry, location) VALUES
(1, 'Google', 'Information Technology', 'Bangalore, India'),
(2, 'Microsoft', 'Enterprise Software', 'Hyderabad, India'),
(3, 'Amazon', 'E-Commerce & Cloud', 'Bangalore, India'),
(4, 'TCS Digital', 'Consulting & Services', 'Delhi NCR, India');

-- 5. Insert Placement Drives
INSERT INTO placement_drives (drive_id, company_id, drive_name, eligibility_cgpa, eligible_department, application_deadline, status) VALUES
(1, 1, 'Google Summer SWE Drive 2027', 8.50, 'Computer Science', '2027-06-30', 'OPEN'),
(2, 2, 'Microsoft Software Engineer Graduate Program', 8.00, 'Computer Science', '2027-05-31', 'OPEN'),
(3, 3, 'Amazon Cloud Support Associate Drive', 7.50, 'Information Technology', '2027-07-15', 'OPEN'),
(4, 4, 'TCS Digital National Qualifier Test (NQT)', 6.50, 'All Engineering', '2027-08-01', 'OPEN');

-- 6. Insert Applications
INSERT INTO applications (application_id, candidate_id, drive_id, application_date, application_status) VALUES
(1, 1, 1, '2025-01-10 10:00:00', 'SHORTLISTED'),
(2, 1, 2, '2025-01-12 11:30:00', 'APPLIED'),
(3, 2, 1, '2025-01-15 09:15:00', 'SHORTLISTED'),
(4, 3, 4, '2025-01-18 14:00:00', 'APPLIED'),
(5, 2, 3, '2025-01-20 10:30:00', 'SELECTED'),
(6, 4, 4, '2025-01-22 09:00:00', 'SHORTLISTED'),
(7, 5, 4, '2025-01-25 11:00:00', 'APPLIED');

-- 7. Insert Questions into Question Bank (including subject, expected keywords, and sample answers for Mock Interviews)
INSERT INTO questions (question_id, question_text, category, difficulty, specialization, subject, expected_keywords, sample_answer, created_by) VALUES
(1, 'Explain the internal working of HashMap in Java and how collisions are resolved.', 'TECHNICAL', 'MEDIUM', 'Java Core', 'Java',
 'hashCode,equals,bucket,array,linked list,tree,red-black,collision,load factor',
 'HashMap stores key-value pairs in an array of buckets using hashCode() to compute the index. Collisions are resolved via chaining (LinkedList, converted to a balanced Red-Black tree in Java 8+ when bucket size exceeds TREEIFY_THRESHOLD=8) and equals() locates the exact key.', 1),
(2, 'What is the difference between synchronized block and synchronized method in Java?', 'TECHNICAL', 'MEDIUM', 'Multithreading', 'Java',
 'monitor,lock,scope,performance,this,class,critical section,concurrency',
 'A synchronized method locks the entire method on the current object (or Class object if static), whereas a synchronized block locks only a specific critical section on a chosen monitor object, reducing lock contention and improving performance.', 1),
(3, 'Describe the ACID properties in relational databases and how transactions guarantee isolation.', 'TECHNICAL', 'MEDIUM', 'Databases', 'SQL',
 'atomicity,consistency,isolation,durability,rollback,commit,locks,mvcc',
 'ACID stands for Atomicity (all-or-nothing via commit/rollback), Consistency (valid state transitions), Isolation (concurrent transactions do not interfere, enforced via locking/MVCC), and Durability (committed changes persist after crashes).', 1),
(4, 'Explain Producer-Consumer problem and how wait() and notify() are used safely with a condition loop.', 'TECHNICAL', 'HARD', 'Concurrency', 'Java',
 'buffer,queue,wait,notifyAll,while,spurious wakeup,synchronized,monitor',
 'Producer-Consumer coordinates threads sharing a bounded buffer. Threads call wait() inside a synchronized while-loop (never an if-statement) to guard against spurious wakeups and race conditions, and invoke notifyAll() after modifying queue state.', 1),
(5, 'Describe a situation where you had a conflict with a team member and how you resolved it.', 'HR', 'EASY', 'Behavioral', 'HR',
 'listen,communication,empathy,compromise,solution,teamwork,respect',
 'Explain the context calmly using the STAR method: describe the disagreement objectively, how you actively listened to their perspective, found common technical or project goals, and reached a constructive resolution.', 1),
(6, 'Where do you see yourself in five years and how does this role align with your aspirations?', 'HR', 'EASY', 'Career Vision', 'HR',
 'growth,skills,leadership,impact,learning,responsibility,architecture',
 'Highlight steady technical growth, mentoring junior engineers, contributing to scalable architecture, and aligning personal learning milestones with the company engineering roadmap.', 1),
(7, 'Tell me about a challenging technical bug you encountered and the methodical steps you took to diagnose and fix it.', 'HR', 'MEDIUM', 'Problem Solving', 'HR',
 'reproduce,logs,root cause,isolate,fix,test,prevent',
 'Detail how you reproduced the bug reliably, inspected logs/stack traces, isolated the root cause using systematic debugging, applied a verified fix, and added regression tests.', 1),
(8, 'What is the difference between an abstract class and an interface in Java?', 'TECHNICAL', 'EASY', 'Object-Oriented Programming', 'OOP',
 'abstract,interface,constructor,multiple inheritance,default,fields,contract,extends,implements',
 'An abstract class can have state (instance fields), constructors, and concrete methods, and supports single inheritance (extends). An interface defines a behavioral contract, supports multiple implementation (implements), and allows default/static methods.', 1),
(9, 'Explain runtime polymorphism (method overriding) vs compile-time polymorphism (method overloading) with examples.', 'TECHNICAL', 'MEDIUM', 'Object-Oriented Programming', 'OOP',
 'overriding,overloading,inheritance,signature,dynamic dispatch,runtime,compile-time',
 'Method overloading resolves at compile time based on parameter lists within the same class. Method overriding occurs in subclasses with the exact same signature and is resolved at runtime via dynamic method dispatch.', 1),
(10, 'How do Encapsulation and Abstraction differ in Object-Oriented Design?', 'TECHNICAL', 'EASY', 'Object-Oriented Programming', 'OOP',
 'private,getters,setters,hiding,implementation,interface,access,data protection',
 'Encapsulation bundles data and methods while restricting direct access using private fields and public getters/setters. Abstraction hides complex internal implementation details and exposes only essential behavior via abstract classes or interfaces.', 1),
(11, 'Explain the difference between INNER JOIN, LEFT JOIN, and GROUP BY with HAVING in SQL.', 'TECHNICAL', 'MEDIUM', 'Relational Databases', 'SQL',
 'inner join,left join,null,aggregate,group by,having,where,filter',
 'INNER JOIN returns matching rows from both tables; LEFT JOIN returns all left rows plus NULLs for unmatched right rows. WHERE filters rows before grouping, whereas HAVING filters aggregated groups after GROUP BY.', 1),
(12, 'What are database indexes (B-Tree) and when can excessive indexing hurt write performance?', 'TECHNICAL', 'HARD', 'Query Optimization', 'SQL',
 'b-tree,lookup,select,insert,update,delete,overhead,storage,cardinality',
 'A B-Tree index speeds up SELECT lookups and WHERE/JOIN clauses by avoiding full table scans, at the cost of extra disk space and slower INSERT/UPDATE/DELETE operations since every index must be updated on writes.', 1),
(13, 'Compare ArrayList and LinkedList in Java in terms of memory layout and time complexity.', 'TECHNICAL', 'EASY', 'Data Structures', 'DSA',
 'array,node,pointer,O(1),O(n),random access,insertion,memory',
 'ArrayList uses a dynamic contiguous array providing O(1) random access by index and better cache locality, while LinkedList uses doubly-linked nodes with O(1) head/tail insertions but O(n) indexed lookup and extra pointer memory.', 1),
(14, 'How do Breadth-First Search (BFS) and Depth-First Search (DFS) differ, and what data structures do they use?', 'TECHNICAL', 'MEDIUM', 'Graphs & Trees', 'DSA',
 'queue,stack,recursion,shortest path,level order,visited,complexity',
 'BFS explores level by level using a Queue and finds shortest paths in unweighted graphs. DFS explores as deep as possible before backtracking using a Stack or recursion; both run in O(V + E) time with a visited set.', 1),
(15, 'Explain how to detect a cycle in a singly linked list in O(1) extra space.', 'TECHNICAL', 'MEDIUM', 'Linked Lists', 'DSA',
 'floyd,tortoise,hare,slow,fast,pointer,O(1),meet',
 'Use Floyd cycle detection (Tortoise and Hare): move a slow pointer by 1 step and a fast pointer by 2 steps. If there is a cycle, they will eventually meet inside the loop in O(n) time and O(1) space.', 1);

-- 8. Insert Interview Requests
INSERT INTO interview_requests (request_id, candidate_id, interviewer_id, interview_type, preferred_date, preferred_time, request_status) VALUES
(1, 1, 1, 'TECHNICAL', '2025-01-05', '10:00:00', 'ACCEPTED'),
(2, 1, 1, 'TECHNICAL', '2025-01-20', '11:00:00', 'ACCEPTED'),
(3, 1, 2, 'HR', '2025-02-01', '14:00:00', 'ACCEPTED'),
(4, 1, 1, 'TECHNICAL', '2025-02-15', '10:30:00', 'ACCEPTED'),
(5, 2, 1, 'TECHNICAL', '2025-02-18', '15:00:00', 'ACCEPTED'),
(6, 3, 3, 'TECHNICAL', '2025-02-25', '16:00:00', 'ACCEPTED'),
(7, 3, 2, 'HR', '2025-03-05', '11:00:00', 'ACCEPTED'),
(8, 4, 1, 'TECHNICAL', '2025-03-10', '10:00:00', 'ACCEPTED'),
(9, 5, 2, 'HR', '2025-03-15', '14:00:00', 'ACCEPTED'),
(10, 2, 1, 'TECHNICAL', '2025-03-18', '15:00:00', 'ACCEPTED'),
(11, 2, 3, 'TECHNICAL', '2025-03-20', '15:30:00', 'PENDING'),
(12, 4, 3, 'TECHNICAL', '2026-12-20', '11:00:00', 'ACCEPTED');

-- 9. Insert Interviews
-- Rahul Sharma (candidate 1): 4 interviews showing clear progression 55 -> 68 -> 78 -> 90
-- Ananya Patel (candidate 2): 2 interviews (88, 92)
-- Vikram Singh (candidate 3): 2 interviews (72, 80)
-- Neha Gupta   (candidate 4): 1 interview  (85)
-- Arjun Reddy  (candidate 5): 1 interview  (70)
INSERT INTO interviews (interview_id, candidate_id, interviewer_id, request_id, interview_type, interview_date, interview_time, interview_status, overall_score) VALUES
(1, 1, 1, 1, 'TECHNICAL', '2025-01-05', '10:00:00', 'COMPLETED', 55.00),
(2, 1, 1, 2, 'TECHNICAL', '2025-01-20', '11:00:00', 'COMPLETED', 68.00),
(3, 1, 2, 3, 'HR',        '2025-02-01', '14:00:00', 'COMPLETED', 78.00),
(4, 1, 1, 4, 'TECHNICAL', '2025-02-15', '10:30:00', 'COMPLETED', 90.00),
(5, 2, 1, 5, 'TECHNICAL', '2025-02-18', '15:00:00', 'COMPLETED', 88.00),
(6, 3, 3, 6, 'TECHNICAL', '2025-02-25', '16:00:00', 'COMPLETED', 72.00),
(7, 3, 2, 7, 'HR',        '2025-03-05', '11:00:00', 'COMPLETED', 80.00),
(8, 4, 1, 8, 'TECHNICAL', '2025-03-10', '10:00:00', 'COMPLETED', 85.00),
(9, 5, 2, 9, 'HR',        '2025-03-15', '14:00:00', 'COMPLETED', 70.00),
(10,2, 1, 10, 'TECHNICAL', '2025-03-18', '15:00:00', 'COMPLETED', 92.00),
(11,4, 3, 12, 'TECHNICAL', '2026-12-20', '11:00:00', 'SCHEDULED', NULL);

-- 10. Insert Feedback
INSERT INTO interview_feedback (feedback_id, interview_id, interviewer_id, feedback_text, overall_score, submitted_at) VALUES
(1, 1, 1, 'Candidate demonstrated foundational awareness of OOP but struggled with concurrency and collection internals.', 55.00, '2025-01-05 11:00:00'),
(2, 2, 1, 'Noticable improvement in Java collections and exception handling. Needs more clarity on thread synchronization.', 68.00, '2025-01-20 12:00:00'),
(3, 3, 2, 'Good communication skills, structured answers, and honest self-assessment during behavioral queries.', 78.00, '2025-02-01 15:00:00'),
(4, 4, 1, 'Outstanding performance! Successfully implemented lock-free patterns and articulated complex DB indexing strategies clearly.', 90.00, '2025-02-15 11:30:00'),
(5, 5, 1, 'Strong grasp of distributed systems, high confidence, and clean code articulation.', 88.00, '2025-02-18 16:00:00'),
(6, 6, 3, 'Solid understanding of database design. Could improve on algorithm complexity analysis.', 72.00, '2025-02-25 17:00:00'),
(7, 7, 2, 'Excellent communication and team orientation. Very honest about limitations and demonstrated growth mindset.', 80.00, '2025-03-05 12:00:00'),
(8, 8, 1, 'Exceptional problem-solving ability. Comfortable with multithreading and JDBC. Ready for senior interviews.', 85.00, '2025-03-10 11:00:00'),
(9, 9, 2, 'Good personality fit and clear career vision. Work on structured storytelling for behavioral rounds.', 70.00, '2025-03-15 15:00:00'),
(10,10, 1, 'Remarkable consistency. Demonstrated deep understanding of cloud systems and distributed architecture.', 92.00, '2025-03-18 16:30:00');

-- 11. Insert Skill Scores (Demonstrating category-wise progression)
-- Interview 1 (Rahul - Score 55)
INSERT INTO skill_scores (feedback_id, skill_name, score) VALUES
(1, 'Technical Knowledge', 50.00),
(1, 'Problem Solving', 55.00),
(1, 'Communication Skills', 60.00),
(1, 'Confidence', 50.00),
(1, 'Logical Thinking', 55.00),
(1, 'Subject Knowledge', 60.00);

-- Interview 2 (Rahul - Score 68)
INSERT INTO skill_scores (feedback_id, skill_name, score) VALUES
(2, 'Technical Knowledge', 65.00),
(2, 'Problem Solving', 70.00),
(2, 'Communication Skills', 65.00),
(2, 'Confidence', 68.00),
(2, 'Logical Thinking', 70.00),
(2, 'Subject Knowledge', 70.00);

-- Interview 3 (Rahul - Score 78)
INSERT INTO skill_scores (feedback_id, skill_name, score) VALUES
(3, 'Technical Knowledge', 75.00),
(3, 'Problem Solving', 75.00),
(3, 'Communication Skills', 82.00),
(3, 'Confidence', 80.00),
(3, 'Logical Thinking', 78.00),
(3, 'Subject Knowledge', 78.00);

-- Interview 4 (Rahul - Score 90)
INSERT INTO skill_scores (feedback_id, skill_name, score) VALUES
(4, 'Technical Knowledge', 92.00),
(4, 'Problem Solving', 90.00),
(4, 'Communication Skills', 88.00),
(4, 'Confidence', 90.00),
(4, 'Logical Thinking', 92.00),
(4, 'Subject Knowledge', 88.00);

-- Interview 5 (Ananya - Score 88)
INSERT INTO skill_scores (feedback_id, skill_name, score) VALUES
(5, 'Technical Knowledge', 90.00),
(5, 'Problem Solving', 88.00),
(5, 'Communication Skills', 85.00),
(5, 'Confidence', 88.00),
(5, 'Logical Thinking', 90.00),
(5, 'Subject Knowledge', 87.00);

-- Interview 6 (Vikram - Score 72)
INSERT INTO skill_scores (feedback_id, skill_name, score) VALUES
(6, 'Technical Knowledge', 70.00),
(6, 'Problem Solving', 72.00),
(6, 'Communication Skills', 68.00),
(6, 'Confidence', 72.00),
(6, 'Logical Thinking', 75.00),
(6, 'Subject Knowledge', 75.00);

-- Interview 7 (Vikram - Score 80)
INSERT INTO skill_scores (feedback_id, skill_name, score) VALUES
(7, 'Technical Knowledge', 75.00),
(7, 'Problem Solving', 78.00),
(7, 'Communication Skills', 85.00),
(7, 'Confidence', 82.00),
(7, 'Logical Thinking', 80.00),
(7, 'Subject Knowledge', 80.00);

-- Interview 8 (Neha - Score 85)
INSERT INTO skill_scores (feedback_id, skill_name, score) VALUES
(8, 'Technical Knowledge', 88.00),
(8, 'Problem Solving', 85.00),
(8, 'Communication Skills', 82.00),
(8, 'Confidence', 84.00),
(8, 'Logical Thinking', 87.00),
(8, 'Subject Knowledge', 84.00);

-- Interview 9 (Arjun - Score 70)
INSERT INTO skill_scores (feedback_id, skill_name, score) VALUES
(9, 'Technical Knowledge', 65.00),
(9, 'Problem Solving', 68.00),
(9, 'Communication Skills', 75.00),
(9, 'Confidence', 72.00),
(9, 'Logical Thinking', 70.00),
(9, 'Subject Knowledge', 70.00);

-- Interview 10 (Ananya - Score 92)
INSERT INTO skill_scores (feedback_id, skill_name, score) VALUES
(10, 'Technical Knowledge', 94.00),
(10, 'Problem Solving', 92.00),
(10, 'Communication Skills', 90.00),
(10, 'Confidence', 92.00),
(10, 'Logical Thinking', 93.00),
(10, 'Subject Knowledge', 91.00);

-- 12. Insert Sample Mock Interviews (Demonstrating Subject-wise Practice & Skill Gap Tracking)
INSERT INTO mock_interviews (mock_interview_id, candidate_id, subject, difficulty, total_questions, overall_score, status, started_at, completed_at) VALUES
(1, 1, 'Java', 'ALL', 3, 86.67, 'COMPLETED', '2025-02-10 10:00:00', '2025-02-10 10:15:00'),
(2, 1, 'SQL',  'ALL', 3, 45.00, 'COMPLETED', '2025-02-12 14:00:00', '2025-02-12 14:12:00'),
(3, 1, 'DSA',  'ALL', 3, 52.00, 'COMPLETED', '2025-02-14 16:00:00', '2025-02-14 16:18:00'),
(4, 3, 'OOP',  'ALL', 3, 78.00, 'COMPLETED', '2025-02-16 11:00:00', '2025-02-16 11:14:00');

INSERT INTO mock_interview_answers (mock_interview_id, question_id, candidate_answer, score_awarded, evaluation_notes) VALUES
(1, 1, 'HashMap computes hashCode to map keys into array buckets and handles collisions using a linked list or red-black tree with equals check.', 90.00, 'Strong coverage of core keywords (hashCode, bucket, collision, tree, equals).'),
(1, 2, 'Synchronized method locks the whole object monitor whereas synchronized block locks only the critical section for better concurrency and performance.', 88.00, 'Clear distinction between monitor scope and performance.'),
(1, 4, 'Producer and consumer use a shared queue with wait inside a while loop and notifyAll inside synchronized block to avoid spurious wakeups.', 82.00, 'Good coverage of wait, while-loop, and notifyAll.'),
(2, 3, 'ACID means Atomicity, Consistency, Isolation, Durability.', 48.00, 'Partial coverage: missed commit/rollback, locks, and MVCC isolation details.'),
(2, 11, 'INNER JOIN matches rows from both tables and LEFT JOIN keeps all rows from left.', 45.00, 'Partial coverage: missed GROUP BY, HAVING, and NULL handling.'),
(2, 12, 'Indexes make SELECT queries faster.', 42.00, 'Brief answer: missed B-Tree structure and write overhead on INSERT/UPDATE/DELETE.'),
(3, 13, 'ArrayList uses an array with O(1) access and LinkedList uses nodes.', 55.00, 'Partial coverage: missed O(n) lookup, insertion comparison, and memory pointers.'),
(3, 14, 'BFS uses a queue for level order traversal and DFS uses recursion or a stack.', 56.00, 'Good core idea; missed shortest path and visited set / O(V+E) complexity.'),
(3, 15, 'Use slow and fast pointers in a loop to detect a cycle.', 45.00, 'Partial coverage: missed Floyd algorithm name and O(1) space complexity.'),
(4, 8, 'Abstract class can have constructors and fields while interface defines a contract and supports multiple inheritance via implements.', 80.00, 'Solid explanation of contract, fields, constructors, and multiple inheritance.'),
(4, 9, 'Overloading has different parameters at compile time while overriding replaces a parent method at runtime using dynamic dispatch.', 78.00, 'Good distinction between compile-time overloading and runtime overriding.'),
(4, 10, 'Encapsulation uses private fields with getters and setters, while abstraction hides complex implementation details.', 76.00, 'Clear coverage of private access, getters/setters, and hiding implementation.');

-- 13. Insert Sample Skill Analysis Snapshots (Computed Skill-wise Gaps & Recommendations)
INSERT INTO skill_analysis (candidate_id, skill_name, average_score, first_score, latest_score, attempt_count, trend_delta, proficiency_level, data_source, recommendation_text) VALUES
(1, 'Java',                 86.67, 86.67, 86.67, 1,  0.00, 'STRONG',   'Mock', 'Strong mastery in Java; challenge yourself with HARD concurrency mock sessions.'),
(1, 'SQL',                  45.00, 45.00, 45.00, 1,  0.00, 'WEAK',     'Mock', 'PRIORITY FOCUS [SQL - 45.0%]: Practice ACID properties, JOINs, GROUP BY, and B-Tree indexing.'),
(1, 'DSA',                  52.00, 52.00, 52.00, 1,  0.00, 'WEAK',     'Mock', 'PRIORITY FOCUS [DSA - 52.0%]: Practice BFS/DFS, cycle detection, and complexity analysis.'),
(1, 'Technical Knowledge',  70.50, 50.00, 92.00, 4, 42.00, 'MODERATE', 'Live', 'Strong upward progression (+42.0 pts); maintain momentum above 75%.'),
(1, 'Problem Solving',      72.50, 55.00, 90.00, 4, 35.00, 'MODERATE', 'Live', 'Consistent improvement (+35.0 pts); practice medium/hard algorithmic problems.'),
(3, 'OOP',                  78.00, 78.00, 78.00, 1,  0.00, 'STRONG',   'Mock', 'Strong foundation in abstraction, inheritance, and polymorphism.');

-- Tag existing questions with relevant target job roles for AI Interviewer
UPDATE questions SET job_role = 'Backend Developer' WHERE subject IN ('Java', 'SQL');
UPDATE questions SET job_role = 'Software Engineer' WHERE subject IN ('DSA', 'OOP');
UPDATE questions SET job_role = 'All Roles'         WHERE subject = 'HR';

-- 14. Insert Sample AI Interview Sessions & Answers
INSERT INTO ai_interview_sessions
(session_id, candidate_id, job_role, target_skills, difficulty, total_questions, overall_score, strengths_summary, weaknesses_summary, detailed_feedback, evaluation_mode, status, started_at, completed_at)
VALUES
(1, 1, 'Backend Developer', 'Java, SQL', 'MEDIUM', 3, 74.33,
 'Strong grasp of Java HashMap internals and concurrency monitors.',
 'Needs deeper coverage of SQL isolation mechanisms (MVCC, locks) and indexing write trade-offs.',
 'Candidate demonstrated confident Java backend fundamentals (88/100 avg on Java) but scored lower on SQL transaction isolation (47/100). Recommended next step: practice SQL MVCC and query optimization.',
 'LOCAL_AI', 'COMPLETED', '2025-03-01 10:00:00', '2025-03-01 10:18:00'),
(2, 2, 'Software Engineer', 'Java, DSA, OOP', 'MEDIUM', 3, 91.00,
 'Consistent technical accuracy across Java collections, graph traversal, and OOP design.',
 'Minor room to elaborate on B-Tree / Red-Black tree threshold constants.',
 'Outstanding AI evaluation across Java, DSA, and OOP. Candidate articulated time/space complexity and concurrency locks clearly.',
 'LOCAL_AI', 'COMPLETED', '2025-03-04 15:00:00', '2025-03-04 15:16:00');

INSERT INTO ai_interview_answers
(session_id, question_id, skill_tag, candidate_answer, score_awarded, ai_feedback, strength_point, weakness_point)
VALUES
(1, 1, 'Java',
 'HashMap computes hashCode to choose an array bucket, resolves collisions via linked list or balanced red-black tree, and compares keys with equals.',
 90.00,
 'AI Evaluation: Strong conceptual clarity covering hashCode, buckets, chaining, treeification, and equals.',
 'Accurate explanation of collision chaining and Java 8 treeification.',
 'Could mention default load factor (0.75).'),
(1, 2, 'Java',
 'A synchronized method locks the whole object monitor whereas a synchronized block locks only the critical section for better performance.',
 86.00,
 'AI Evaluation: Clear comparison of monitor lock scope and reduced contention.',
 'Good distinction between method-level and block-level monitor locks.',
 'Mention static method class-level monitor locking.'),
(1, 3, 'SQL',
 'ACID stands for Atomicity, Consistency, Isolation, and Durability in databases.',
 47.00,
 'AI Evaluation: Correctly named ACID terms, but missed explaining commit/rollback and isolation via MVCC or locks.',
 'Correctly recalled the four ACID pillars.',
 'Missing commit/rollback mechanics and MVCC/lock-based isolation.'),
(2, 8, 'OOP',
 'An abstract class supports constructors, fields, and single inheritance with extends, while an interface defines a behavioral contract supporting multiple implementation via implements.',
 92.00,
 'AI Evaluation: Complete, structured comparison covering state, constructors, and inheritance model.',
 'Strong mastery of abstract class vs interface contracts.',
 'None significant.'),
(2, 14, 'DSA',
 'BFS uses a Queue for level-order shortest path in unweighted graphs while DFS uses recursion or a Stack with a visited set in O(V+E) complexity.',
 91.00,
 'AI Evaluation: Excellent breakdown of Queue vs Stack, shortest-path property, and O(V+E) complexity.',
 'Clear graph traversal data structure and complexity reasoning.',
 'None significant.'),
(2, 4, 'Java',
 'Producer-Consumer shares a bounded buffer where threads use synchronized wait inside a while loop to avoid spurious wakeups and call notifyAll.',
 90.00,
 'AI Evaluation: Nailed the synchronized while-loop guard against spurious wakeups and notifyAll signaling.',
 'Accurate concurrency synchronization pattern.',
 'None significant.');
