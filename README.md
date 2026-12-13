# InterviewHub – AI-Powered Interview Management & Skill Gap Platform

> **A Pure Core Java 17 + JDBC + MySQL Console-Based Application**  
> Transformed into an **AI-Powered Interview & Performance Analytics Platform** built on Object-Oriented Design, DAO Architecture, Java Collections, and Multithreading.

---

## 📌 Project Overview
**InterviewHub** is an AI-driven technical and behavioral interview preparation and evaluation platform. Candidates select a target **Job Role** and **Skills**, complete interactive one-on-one interviews conducted by the **AI Interviewer**, receive rubric-based scoring (`0–100`), per-question strengths/weaknesses, and detailed feedback, practice independently in **Mock Interview Mode**, and track progression through **AI-Powered Skill Gap Analysis**. Administrators manage users, candidates, the role/skill-tagged question bank, campus placement drives, and global platform analytics.

### Key Features
1. **AI Interviewer (`LocalAIEngine` + Optional `ExternalAIProvider`)**:
   - Generates and selects role- and skill-specific interview questions (`Backend Developer`, `Software Engineer`, `Java`, `SQL`, `DSA`, `OOP`, `HR`, etc.).
   - Asks questions one by one, evaluates candidate responses, assigns scores (`0–100`), identifies strengths & weaknesses, and generates comprehensive feedback.
   - Persists sessions, generated questions, answers, and evaluations in MySQL (`ai_interview_sessions`, `ai_interview_answers`).
   - Optionally connects to an OpenAI-compatible API via `AI_API_KEY` environment variable (never hardcoded) with automatic fallback to `LocalAIEngine`.
2. **Mock Interview Mode**:
   - Independent subject- and difficulty-filtered practice sessions with automated keyword + depth scoring, model answer hints, and persistent history (`mock_interviews`, `mock_interview_answers`).
3. **AI-Powered Skill Gap Analysis**:
   - Aggregates scores chronologically across AI Interviews, Mock Interviews, and historical evaluations.
   - Classifies competencies into **Strong ($\ge 75\%$)**, **Developing ($60\text{--}74.99\%$)**, and **Weak / Priority Gaps ($< 60\%$)**, tracks multi-attempt trends, recommends matching practice questions from MySQL, and persists snapshots in `skill_analysis`.
4. **Admin Governance & Placement Drives**:
   - Full Question Bank CRUD (`job_role`, `subject`, `expected_keywords`, `sample_answer`), Candidate management, AI Interview session & historical feedback inspection, Placement Drive eligibility evaluation (`Eligible`), and global `SystemStatistics`.

---

## 🛠️ Technology Stack
- **Language**: Java 17 (Pure Core Java, OOP Strategy Pattern & Interfaces)
- **Database**: MySQL 8.0+ (16 Normalized Tables in 3NF)
- **Connectivity**: JDBC (MySQL Connector/J 8.3.0) with `PreparedStatement` & ACID Transactions
- **Build & Testing**: Apache Maven 3.9+ & JUnit 5 (JUnit Jupiter 5.10.2)
- **Interface**: Menu-driven Interactive Console Application (`Scanner` over `System.in`)
- **Security**: `PBKDF2WithHmacSHA256` Password Hashing + Environment-based AI API Key Configuration

---

## 📂 Project Architecture

```
Interview-Backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/interviewhub/
│   │   │       ├── Main.java                          # Application Entry Point
│   │   │       ├── collections/
│   │   │       │   └── CollectionManager.java         # Milestone 2 Collections
│   │   │       ├── dao/
│   │   │       │   ├── AIInterviewDAO.java            # AI Sessions & Answers (ACID Tx)
│   │   │       │   ├── ApplicationDAO.java
│   │   │       │   ├── CandidateDAO.java
│   │   │       │   ├── CompanyDAO.java
│   │   │       │   ├── FeedbackDAO.java               # Historical Feedback & System Stats
│   │   │       │   ├── InterviewDAO.java
│   │   │       │   ├── InterviewRequestDAO.java
│   │   │       │   ├── InterviewerDAO.java            # Legacy Historical DAO
│   │   │       │   ├── MockInterviewDAO.java          # Mock Practice Persistence
│   │   │       │   ├── PlacementDriveDAO.java
│   │   │       │   ├── QuestionDAO.java               # Role/Subject Question Bank
│   │   │       │   ├── SkillAnalysisDAO.java          # Persisted Skill Gap Snapshots
│   │   │       │   └── UserDAO.java
│   │   │       ├── database/
│   │   │       │   └── DBConnection.java              # JDBC Connection Manager
│   │   │       ├── exceptions/                        # Domain Custom Exceptions
│   │   │       ├── interfaces/
│   │   │       │   ├── AIInterviewEngine.java         # AI Question & Evaluation Contract
│   │   │       │   ├── Eligible.java                  # Academic Rubric Interface
│   │   │       │   └── Evaluatable.java               # Implemented by AI & Mock Sessions
│   │   │       ├── model/                             # Encapsulated Domain Models
│   │   │       │   ├── AIInterviewAnswer.java
│   │   │       │   ├── AIInterviewSession.java
│   │   │       │   ├── Admin.java
│   │   │       │   ├── Candidate.java
│   │   │       │   ├── CandidateStatistics.java
│   │   │       │   ├── MockInterview.java
│   │   │       │   ├── MockInterviewAnswer.java
│   │   │       │   ├── Question.java
│   │   │       │   ├── SkillGapReport.java
│   │   │       │   ├── SubjectPerformance.java
│   │   │       │   ├── Student.java
│   │   │       │   ├── SystemStatistics.java
│   │   │       │   └── User.java
│   │   │       ├── service/                           # Business Logic Layer
│   │   │       │   ├── AIInterviewerService.java
│   │   │       │   ├── AdminService.java
│   │   │       │   ├── AuthService.java               # Admin & Candidate Authentication
│   │   │       │   ├── CandidateService.java
│   │   │       │   ├── ExternalAIProvider.java        # Optional Env-Configured LLM Client
│   │   │       │   ├── LocalAIEngine.java             # Default Core Java AI Engine
│   │   │       │   ├── MockInterviewService.java
│   │   │       │   └── SkillGapService.java
│   │   │       ├── threads/                           # Milestones 3 & 4 Concurrency
│   │   │       ├── ui/
│   │   │       │   └── ConsoleUI.java                 # Role-Based Console Interface
│   │   │       └── utils/
│   │   │           ├── InputValidator.java
│   │   │           └── PasswordUtil.java              # PBKDF2 Hashing
│   │   └── resources/
│   │       ├── database.properties.example            # Credentials Template
│   │       └── database.properties                    # Local Config (Git-ignored)
│   └── test/
│       └── java/com/interviewhub/
│           ├── collections/CollectionsTest.java
│           ├── features/
│           │   ├── AIInterviewerTest.java
│           │   └── MockAndSkillGapTest.java
│           ├── oop/ModelValidationTest.java
│           └── threads/
│               ├── AsyncPipelineTest.java
│               └── ConcurrencyTest.java
├── database/
│   ├── schema.sql                                     # Complete 16-Table 3NF DDL Script
│   ├── sample_data.sql                                # Seed Records (Users, AI, Mock, Skills)
│   ├── migration_upgrade.sql                          # Non-Destructive DB Upgrade Script
│   └── demo_queries.sql                               # MySQL Workbench Presentation Queries
├── documentation/
│   ├── project_overview.md
│   ├── class_diagram.md
│   ├── database_design.md                             # Updated 16-Table ER Diagram & Docs
│   ├── testing_evidence.md
│   └── viva_preparation.md
├── pom.xml
├── mvnw.cmd
├── run.bat
└── README.md
```

---

## 🎓 Academic Assessment Milestones

| Milestone | Topics Covered | Implementation |
| :--- | :--- | :--- |
| **Milestone 1** | OOP, Inheritance, Interfaces, Custom Exceptions | `User` → `Student` → `Candidate`, `Eligible` in `PlacementDrive`, `Evaluatable` in `AIInterviewSession`/`MockInterview`/`Interview`, `AIInterviewEngine` strategy pattern. |
| **Milestone 2** | Java Collections & Record Management | `ArrayList`, `HashMap` lookup caches, `HashSet` uniqueness, `Comparator` sorting, multi-source score aggregation in `SkillGapService`. |
| **Milestone 3** | Multithreading & Synchronization | `SlotManager` synchronized critical section preventing race conditions (`5` threads competing for `2` slots). |
| **Milestone 4** | Producer-Consumer & Executor Framework | `TaskQueue` (`wait()`/`notifyAll()`), `ExecutorService` fixed thread pool with `Callable`/`Future`. |
| **Milestone 5** | JDBC & MySQL Relational Database | 16 normalized tables, DAO pattern, 100% `PreparedStatement`, atomic ACID transactions in `AIInterviewDAO`, `MockInterviewDAO`, `FeedbackDAO`, and `SkillAnalysisDAO`. |

---

## 🚀 Setup & Execution Guide

### 1. Database Configuration
1. **Fresh setup** in MySQL Workbench or CLI:
   ```sql
   SOURCE database/schema.sql;
   SOURCE database/sample_data.sql;
   ```
   *(Or run `database/migration_upgrade.sql` to upgrade an existing `interviewhub_db` without deleting records.)*
2. Configure `src/main/resources/database.properties` (copied from `database.properties.example`):
   ```properties
   db.url=jdbc:mysql://localhost:3306/interviewhub_db?useSSL=false&allowPublicKeyRetrieval=true&connectionTimeZone=LOCAL
   db.user=root
   db.password=YOUR_MYSQL_PASSWORD_HERE
   ```
3. *(Optional)* Enable an external OpenAI-compatible AI endpoint via environment variables (never hardcoded):
   ```powershell
   $env:AI_API_KEY="your_api_key"
   ```

### 2. Compile, Test & Run
```powershell
# Run directly with compiled bin/
.\run.bat

# Or via Maven (when Maven is installed)
.\mvnw.cmd clean test
.\mvnw.cmd exec:java
```

---

## 🔑 Default Credentials (from `sample_data.sql`)

| Role | Email | Password | Details |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@interviewhub.com` | `Admin@123` | System Administrator |
| **Admin** | `parth.admin@interviewhub.com` | `123456` | Parth Budhiraja (Admin) |
| **Candidate** | `pbudhiraja791@gmail.com` | `123456` | Parth Budhiraja (STU202401, CS) |
| **Candidate** | `ananya.patel@college.edu` | `Password@123` | Ananya Patel (STU202402, IT) |
| **Candidate** | `vikram.singh@college.edu` | `Password@123` | Vikram Singh (STU202403, CS) |

*(Legacy human `INTERVIEWER` accounts are retired; candidates interact directly with the **AI Interviewer**.)*
