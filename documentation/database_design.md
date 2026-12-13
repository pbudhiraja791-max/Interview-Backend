# Database Architecture & Relational Design

## 1. Entity-Relationship Diagram (Mermaid)

```mermaid
erDiagram
    USERS ||--o| CANDIDATES : "one-to-one (profile)"
    USERS ||--o| INTERVIEWERS : "one-to-one (profile)"
    USERS ||--o{ QUESTIONS : "creates"

    COMPANIES ||--o{ PLACEMENT_DRIVES : "sponsors"
    CANDIDATES ||--o{ APPLICATIONS : "submits"
    PLACEMENT_DRIVES ||--o{ APPLICATIONS : "receives"

    CANDIDATES ||--o{ INTERVIEW_REQUESTS : "requests"
    INTERVIEWERS ||--o{ INTERVIEW_REQUESTS : "receives"

    CANDIDATES ||--o{ INTERVIEWS : "attends"
    INTERVIEWERS ||--o{ INTERVIEWS : "conducts"
    INTERVIEW_REQUESTS ||--o| INTERVIEWS : "originates"

    INTERVIEWS ||--|| INTERVIEW_FEEDBACK : "has evaluation"
    INTERVIEW_FEEDBACK ||--|{ SKILL_SCORES : "contains rubric scores"

    CANDIDATES ||--o{ MOCK_INTERVIEWS : "practices"
    MOCK_INTERVIEWS ||--|{ MOCK_INTERVIEW_ANSWERS : "records answers"
    QUESTIONS ||--o{ MOCK_INTERVIEW_ANSWERS : "evaluated in"

    CANDIDATES ||--o{ SKILL_ANALYSIS : "tracks skill gaps"

    CANDIDATES ||--o{ AI_INTERVIEW_SESSIONS : "attends AI interviews"
    AI_INTERVIEW_SESSIONS ||--|{ AI_INTERVIEW_ANSWERS : "evaluates answers"
    QUESTIONS ||--o{ AI_INTERVIEW_ANSWERS : "asked in AI interview"

    USERS {
        int user_id PK
        string name
        string email UK
        string password_hash
        string password_salt
        string role
        string status
        timestamp created_at
    }

    CANDIDATES {
        int candidate_id PK
        int user_id FK
        string student_id UK
        string department
        decimal cgpa
        int graduation_year
        string specialization
    }

    INTERVIEWERS {
        int interviewer_id PK
        int user_id FK
        string expertise
        int experience_years
        string specialization
        string organization
    }

    COMPANIES {
        int company_id PK
        string company_name UK
        string industry
        string location
    }

    PLACEMENT_DRIVES {
        int drive_id PK
        int company_id FK
        string drive_name
        decimal eligibility_cgpa
        string eligible_department
        date application_deadline
        string status
    }

    APPLICATIONS {
        int application_id PK
        int candidate_id FK
        int drive_id FK
        timestamp application_date
        string application_status
    }

    INTERVIEW_REQUESTS {
        int request_id PK
        int candidate_id FK
        int interviewer_id FK
        string interview_type
        date preferred_date
        time preferred_time
        string request_status
        timestamp created_at
    }

    INTERVIEWS {
        int interview_id PK
        int candidate_id FK
        int interviewer_id FK
        int request_id FK
        string interview_type
        date interview_date
        time interview_time
        string interview_status
        decimal overall_score
        timestamp created_at
    }

    QUESTIONS {
        int question_id PK
        text question_text
        string category
        string difficulty
        string specialization
        string subject
        text expected_keywords
        text sample_answer
        int created_by FK
    }

    INTERVIEW_FEEDBACK {
        int feedback_id PK
        int interview_id FK
        int interviewer_id FK
        text feedback_text
        decimal overall_score
        timestamp submitted_at
    }

    SKILL_SCORES {
        int skill_score_id PK
        int feedback_id FK
        string skill_name
        decimal score
    }

    MOCK_INTERVIEWS {
        int mock_interview_id PK
        int candidate_id FK
        string subject
        string difficulty
        int total_questions
        decimal overall_score
        string status
        timestamp started_at
        timestamp completed_at
    }

    MOCK_INTERVIEW_ANSWERS {
        int answer_id PK
        int mock_interview_id FK
        int question_id FK
        text candidate_answer
        decimal score_awarded
        string evaluation_notes
        timestamp answered_at
    }

    SKILL_ANALYSIS {
        int analysis_id PK
        int candidate_id FK
        string skill_name
        decimal average_score
        decimal first_score
        decimal latest_score
        int attempt_count
        decimal trend_delta
        string proficiency_level
        string data_source
        string recommendation_text
        timestamp last_analyzed_at
    }

    AI_INTERVIEW_SESSIONS {
        int session_id PK
        int candidate_id FK
        string job_role
        string target_skills
        string difficulty
        int total_questions
        decimal overall_score
        text strengths_summary
        text weaknesses_summary
        text detailed_feedback
        string evaluation_mode
        string status
        timestamp started_at
        timestamp completed_at
    }

    AI_INTERVIEW_ANSWERS {
        int answer_id PK
        int session_id FK
        int question_id FK
        string skill_tag
        text candidate_answer
        decimal score_awarded
        text ai_feedback
        string strength_point
        string weakness_point
        timestamp answered_at
    }
```

---

## 2. Table Catalog & Purpose (14 Normalized Tables)

| # | Table Name | Primary Key | Foreign Keys | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| 1 | `users` | `user_id` | — | Core authentication, PBKDF2 hash/salt credentials, role (`ADMIN`, `CANDIDATE`, `INTERVIEWER`), and account status. |
| 2 | `candidates` | `candidate_id` | `user_id -> users(user_id)` | Academic and specialization profile for student candidates (`student_id`, `department`, `cgpa`, `graduation_year`). |
| 3 | `interviewers` | `interviewer_id` | `user_id -> users(user_id)` | Professional profile for industry/HR interviewers (`expertise`, `experience_years`, `organization`). |
| 4 | `companies` | `company_id` | — | Campus placement partner companies. |
| 5 | `placement_drives` | `drive_id` | `company_id -> companies(company_id)` | Campus recruitment drives with CGPA and department eligibility rules. |
| 6 | `applications` | `application_id` | `candidate_id -> candidates`, `drive_id -> placement_drives` | Tracks student applications and shortlisting/selection status. |
| 7 | `questions` | `question_id` | `created_by -> users(user_id)` | Shared Technical & HR question bank, categorized by `subject` (`Java`, `SQL`, `DSA`, `OOP`, `HR`), `expected_keywords`, and `sample_answer`. |
| 8 | `interview_requests` | `request_id` | `candidate_id -> candidates`, `interviewer_id -> interviewers` | Candidate requests for scheduled live interviews (`PENDING`, `ACCEPTED`, `REJECTED`, `CANCELLED`). |
| 9 | `interviews` | `interview_id` | `candidate_id`, `interviewer_id`, `request_id` | Confirmed scheduled, completed, or cancelled live interview sessions and final overall scores. |
| 10 | `interview_feedback` | `feedback_id` | `interview_id -> interviews`, `interviewer_id -> interviewers` | Written qualitative feedback and overall score submitted by interviewers. |
| 11 | `skill_scores` | `skill_score_id` | `feedback_id -> interview_feedback(feedback_id)` | Granular per-skill rubric ratings (`0.00–100.00`) linked to each live feedback record. |
| 12 | `mock_interviews` | `mock_interview_id` | `candidate_id -> candidates(candidate_id)` | Independent candidate self-practice sessions filtered by subject and difficulty. |
| 13 | `mock_interview_answers` | `answer_id` | `mock_interview_id -> mock_interviews`, `question_id -> questions` | Per-question candidate responses, rubric scores, and automated evaluation feedback. |
| 14 | `skill_analysis` | `analysis_id` | `candidate_id -> candidates(candidate_id)` | Persisted skill-wise averages, first-to-latest progression deltas, proficiency tiers (`STRONG`/`MODERATE`/`WEAK`), and improvement recommendations. |
| 15 | `ai_interview_sessions` | `session_id` | `candidate_id -> candidates(candidate_id)` | AI-conducted interview sessions tailored to target `job_role` and `target_skills`, with overall score, strengths, weaknesses, and detailed AI feedback. |
| 16 | `ai_interview_answers` | `answer_id` | `session_id -> ai_interview_sessions`, `question_id -> questions` | Per-question candidate answers, AI scores, feedback, strength points, and weakness points. |

---

## 3. Relational Normalization & Integrity Rules

The database adheres strictly to **Third Normal Form (3NF)**:
1. **1NF**: Atomic column values, surrogate primary keys, and zero repeating groups.
2. **2NF**: Non-key columns depend entirely on each table's full primary key.
3. **3NF**: No transitive dependencies (`users` stores identity/auth; `candidates` and `interviewers` hold role-specific details; `skill_scores` and `mock_interview_answers` factor out multi-valued details).

### Key Constraints
- **Unique Constraints**: `users(email)`, `candidates(student_id)`, `candidates(user_id)`, `applications(candidate_id, drive_id)`, `interviews(request_id)`, `interview_feedback(interview_id)`, and `skill_analysis(candidate_id, skill_name)`.
- **Check Constraints**: `cgpa` in `[0.00, 10.00]`, scores (`overall_score`, `score`, `score_awarded`, `average_score`) in `[0.00, 100.00]`, `total_questions > 0`, `attempt_count > 0`.
- **Referential Actions**: `ON DELETE CASCADE` on profile, feedback, mock session, and skill analysis child tables; `ON DELETE SET NULL` on `questions(created_by)` and `interviews(request_id)`.

---

## 4. Database Transactions (ACID Compliance)

1. **`FeedbackDAO.submitEvaluationTransaction()`**: Inserts `interview_feedback`, batch-inserts `skill_scores`, and updates `interviews` (`COMPLETED` + `overall_score`) inside one atomic transaction with `rollback()` on error.
2. **`MockInterviewDAO.saveCompletedMockInterviewTransaction()`**: Inserts `mock_interviews` and batch-inserts all `mock_interview_answers` inside a single transaction.
3. **`SkillAnalysisDAO.saveOrUpdateCandidateAnalysis()`**: Batch-upserts all `skill_analysis` snapshots for a candidate atomically using `ON DUPLICATE KEY UPDATE`.

---

## 5. Presentation Demo Queries

Open [demo_queries.sql](../database/demo_queries.sql) directly in **MySQL Workbench** to run live demonstration queries for every table and feature.
