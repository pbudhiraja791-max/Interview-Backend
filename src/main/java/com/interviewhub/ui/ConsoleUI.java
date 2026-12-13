package com.interviewhub.ui;

import com.interviewhub.collections.CollectionManager;
import com.interviewhub.database.DBConnection;
import com.interviewhub.exceptions.*;
import com.interviewhub.model.*;
import com.interviewhub.service.AIInterviewerService;
import com.interviewhub.service.AdminService;
import com.interviewhub.service.AuthService;
import com.interviewhub.service.CandidateService;
import com.interviewhub.service.MockInterviewService;
import com.interviewhub.service.SkillGapService;
import com.interviewhub.threads.AsyncPipelineManager;
import com.interviewhub.threads.InterviewReservationTask;
import com.interviewhub.utils.InputValidator;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Menu-Driven Console User Interface for InterviewHub (AI-Powered Interview Platform).
 * Handles Candidate and Admin workflows, interactive AI Interviews, Skill Gap Analysis,
 * and system analytics.
 */
public class ConsoleUI {

    private final Scanner scanner;
    private final AuthService authService;
    private final CandidateService candidateService;
    private final AdminService adminService;
    private final AIInterviewerService aiInterviewerService;
    private final MockInterviewService mockInterviewService;
    private final SkillGapService skillGapService;
    private final CollectionManager collectionManager;

    public ConsoleUI(Scanner scanner) {
        this.scanner = scanner;
        this.authService = new AuthService();
        this.candidateService = new CandidateService();
        this.adminService = new AdminService();
        this.aiInterviewerService = new AIInterviewerService();
        this.mockInterviewService = new MockInterviewService();
        this.skillGapService = new SkillGapService();
        this.collectionManager = new CollectionManager();
    }

    public void start() {
        boolean running = true;
        while (running) {
            printHeader("INTERVIEWHUB - AI INTERVIEW PLATFORM");
            System.out.println("1. Candidate Registration");
            System.out.println("2. Candidate Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Run Milestone 3: Multithreading & Synchronization Demo");
            System.out.println("5. Run Milestone 4: Producer-Consumer & Executor Framework Demo");
            System.out.println("6. Run Milestone 2: Collections In-Memory Analytics Demo");
            System.out.println("7. Test Database Connection");
            System.out.println("8. Exit Application");
            System.out.print("\nEnter your choice (1-8): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleCandidateRegistration();
                    break;
                case "2":
                    handleCandidateLogin();
                    break;
                case "3":
                    handleAdminLogin();
                    break;
                case "4":
                    InterviewReservationTask.runConcurrencySimulation();
                    pauseForEnter();
                    break;
                case "5":
                    AsyncPipelineManager.runProducerConsumerSimulation();
                    System.out.println();
                    AsyncPipelineManager.runExecutorServiceSimulation();
                    pauseForEnter();
                    break;
                case "6":
                    runCollectionsDemo();
                    pauseForEnter();
                    break;
                case "7":
                    testDb();
                    pauseForEnter();
                    break;
                case "8":
                    System.out.println("\nThank you for using InterviewHub. Goodbye!");
                    running = false;
                    break;
                default:
                    printError("Invalid option. Please choose a number from 1 to 8.");
            }
        }
    }

    // ==================== AUTHENTICATION HANDLERS ====================

    private void handleCandidateRegistration() {
        printHeader("CANDIDATE REGISTRATION");
        try {
            System.out.print("Enter Full Name: ");
            String name = scanner.nextLine();

            System.out.print("Enter Email Address: ");
            String email = scanner.nextLine();

            System.out.print("Create Password (min 6 characters): ");
            String password = scanner.nextLine();

            System.out.print("Enter College Student ID (e.g. STU202501): ");
            String studentId = scanner.nextLine();

            System.out.print("Enter Department (e.g. Computer Science): ");
            String dept = scanner.nextLine();

            System.out.print("Enter Current CGPA (0.00 - 10.00): ");
            double cgpa = Double.parseDouble(scanner.nextLine().trim());

            System.out.print("Enter Expected Graduation Year (e.g. 2026): ");
            int year = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter Specialization (e.g. Software Engineering): ");
            String spec = scanner.nextLine();

            Candidate registered = authService.registerCandidate(name, email, password, studentId, dept, cgpa, year, spec);
            printSuccess("Registration successful! Welcome, " + registered.getName() + " (Candidate ID: " + registered.getCandidateId() + ").");
            printSuccess("You may now log in using option 2.");

        } catch (NumberFormatException e) {
            printError("Invalid number format for CGPA or Graduation Year.");
        } catch (InvalidEmailException | DuplicateRecordException | IllegalArgumentException e) {
            printError(e.getMessage());
        } catch (SQLException e) {
            printError("Database error during registration: " + e.getMessage());
        }
        pauseForEnter();
    }

    private void handleCandidateLogin() {
        printHeader("CANDIDATE LOGIN");
        System.out.print("Email Address: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            User user = authService.login(email, password);
            if (!(user instanceof Candidate)) {
                printError("This account does not have CANDIDATE privileges.");
                return;
            }
            Candidate candidate = (Candidate) user;
            printSuccess("Login successful! Welcome back, " + candidate.getName() + ".");
            candidateDashboard(candidate);
        } catch (UnauthorizedAccessException | InvalidEmailException e) {
            printError(e.getMessage());
        } catch (SQLException e) {
            printError("Database error during login: " + e.getMessage());
        }
    }

    private void handleAdminLogin() {
        printHeader("ADMIN LOGIN");
        System.out.print("Email Address: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            User user = authService.login(email, password);
            if (!(user instanceof Admin)) {
                printError("This account does not have ADMIN privileges.");
                return;
            }
            Admin admin = (Admin) user;
            printSuccess("Admin authentication verified. Welcome, " + admin.getName() + ".");
            adminDashboard(admin);
        } catch (UnauthorizedAccessException | InvalidEmailException e) {
            printError(e.getMessage());
        } catch (SQLException e) {
            printError("Database error during login: " + e.getMessage());
        }
    }

    // ==================== CANDIDATE DASHBOARD ====================

    private void candidateDashboard(Candidate candidate) {
        boolean active = true;
        while (active) {
            printHeader("CANDIDATE DASHBOARD - " + candidate.getName());
            System.out.println("1.  View My Profile");
            System.out.println("2.  Update My Profile");
            System.out.println("3.  Start AI Interview (Role & Skills Evaluation)");
            System.out.println("4.  View My AI Interview History & Detailed Feedback");
            System.out.println("5.  Start Quick Mock Practice Session");
            System.out.println("6.  View Mock Practice History & Scores");
            System.out.println("7.  View AI-Powered Skill Gap Analysis & Improvement Plan");
            System.out.println("8.  View My Comprehensive Performance Report");
            System.out.println("9.  View AI Evaluation & Mock History");
            System.out.println("10. View Campus Placement Drives & Apply");
            System.out.println("11. View My Placement Drive Applications");
            System.out.println("12. Logout");
            System.out.print("\nEnter your choice (1-12): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    viewCandidateProfile(candidate);
                    break;
                case "2":
                    updateCandidateProfile(candidate);
                    break;
                case "3":
                    startAIInterview(candidate);
                    break;
                case "4":
                    viewAIInterviewHistory(candidate);
                    break;
                case "5":
                    startMockInterview(candidate);
                    break;
                case "6":
                    viewMockInterviewHistory(candidate);
                    break;
                case "7":
                    viewCandidateSkillGapReport(candidate);
                    break;
                case "8":
                    viewCandidatePerformanceReport(candidate);
                    break;
                case "9":
                    viewCandidateHistory(candidate);
                    break;
                case "10":
                    viewAndApplyPlacementDrives(candidate);
                    break;
                case "11":
                    viewMyApplications(candidate);
                    break;
                case "12":
                    printSuccess("Logging out from Candidate account...");
                    active = false;
                    break;
                default:
                    printError("Invalid option.");
            }
            if (active) pauseForEnter();
        }
    }

    private void viewCandidateProfile(Candidate candidate) {
        try {
            Candidate c = candidateService.getProfile(candidate.getCandidateId());
            printHeader("CANDIDATE PROFILE");
            System.out.println("Candidate ID       : " + c.getCandidateId());
            System.out.println("Student ID         : " + c.getStudentId());
            System.out.println("Full Name          : " + c.getName());
            System.out.println("Email Address      : " + c.getEmail());
            System.out.println("Department         : " + c.getDepartment());
            System.out.printf("CGPA               : %.2f / 10.00%n", c.getCgpa());
            System.out.println("Graduation Year    : " + c.getGraduationYear());
            System.out.println("Specialization     : " + c.getSpecialization());
            System.out.println("Account Status     : " + c.getStatus());
        } catch (SQLException e) {
            printError("Failed to fetch profile: " + e.getMessage());
        }
    }

    private void updateCandidateProfile(Candidate candidate) {
        printHeader("UPDATE PROFILE");
        try {
            System.out.print("New Full Name (" + candidate.getName() + "): ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) candidate.setName(name);

            System.out.print("New Department (" + candidate.getDepartment() + "): ");
            String dept = scanner.nextLine().trim();
            if (!dept.isEmpty()) candidate.setDepartment(dept);

            System.out.print("New CGPA (" + candidate.getCgpa() + "): ");
            String cgpaStr = scanner.nextLine().trim();
            if (!cgpaStr.isEmpty()) candidate.setCgpa(Double.parseDouble(cgpaStr));

            System.out.print("New Graduation Year (" + candidate.getGraduationYear() + "): ");
            String yrStr = scanner.nextLine().trim();
            if (!yrStr.isEmpty()) candidate.setGraduationYear(Integer.parseInt(yrStr));

            System.out.print("New Specialization (" + candidate.getSpecialization() + "): ");
            String spec = scanner.nextLine().trim();
            if (!spec.isEmpty()) candidate.setSpecialization(spec);

            candidateService.updateProfile(candidate);
            printSuccess("Profile updated successfully!");
        } catch (Exception e) {
            printError("Update failed: " + e.getMessage());
        }
    }

    private void startAIInterview(Candidate candidate) {
        printHeader("AI INTERVIEWER (" + aiInterviewerService.getActiveEngineMode() + ")");
        try {
            List<String> dbRoles = aiInterviewerService.getAvailableJobRoles();
            List<String> roles = new ArrayList<>();
            roles.add("Backend Developer");
            roles.add("Software Engineer");
            for (String r : dbRoles) {
                if (!"Backend Developer".equalsIgnoreCase(r) && !"Software Engineer".equalsIgnoreCase(r)) {
                    roles.add(r);
                }
            }
            System.out.println("Select Target Job Role:");
            for (int i = 0; i < roles.size(); i++) {
                System.out.printf("  %d. %s%n", i + 1, roles.get(i));
            }
            System.out.print("Enter choice (1-" + roles.size() + " or custom role name): ");
            String roleInput = scanner.nextLine().trim();
            String jobRole = "Software Engineer";
            Integer roleIdx = InputValidator.parseInteger(roleInput);
            if (roleIdx != null && roleIdx >= 1 && roleIdx <= roles.size()) {
                jobRole = roles.get(roleIdx - 1);
            } else if (!roleInput.isEmpty()) {
                jobRole = roleInput;
            }

            List<String> availableSkills = aiInterviewerService.getAvailableSkills();
            if (!availableSkills.isEmpty()) {
                System.out.println("Available Question Bank Skills: " + String.join(" | ", availableSkills));
            }
            System.out.print("Enter Target Skills (comma-separated, e.g. Java, SQL, DSA): ");
            String rawSkills = scanner.nextLine().trim();
            List<String> skills = new ArrayList<>();
            if (!rawSkills.isEmpty()) {
                for (String s : rawSkills.split(",")) {
                    if (!s.trim().isEmpty()) skills.add(s.trim());
                }
            }
            if (skills.isEmpty()) {
                skills.add("Java");
                skills.add("OOP");
            }

            System.out.print("Select Difficulty (ALL | EASY | MEDIUM | HARD) [default MEDIUM]: ");
            String difficulty = scanner.nextLine().trim().toUpperCase();
            if (difficulty.isEmpty()) difficulty = "MEDIUM";

            System.out.print("Number of Questions (1-6) [default 4]: ");
            String countStr = scanner.nextLine().trim();
            Integer parsedCount = InputValidator.parseInteger(countStr);
            int questionCount = (parsedCount != null && parsedCount >= 1 && parsedCount <= 6) ? parsedCount : 4;

            List<Question> questions = aiInterviewerService.prepareInterviewQuestions(
                    jobRole, skills, difficulty, questionCount);

            System.out.println("\n[AI INTERVIEWER READY] Role: " + jobRole + " | Skills: " + String.join(", ", skills));
            System.out.println("The AI Interviewer will ask " + questions.size() + " questions one by one.\n");

            List<AIInterviewAnswer> evaluatedAnswers = new ArrayList<>();
            int qNum = 1;
            for (Question q : questions) {
                System.out.println("--------------------------------------------------------------");
                System.out.printf("AI Question %d/%d [%s | %s]:%n",
                        qNum++, questions.size(),
                        q.getSubject() != null ? q.getSubject() : q.getSpecialization(),
                        q.getDifficulty());
                System.out.println(q.getQuestionText());
                System.out.print("\nYour Answer: ");
                String ansText = scanner.nextLine();

                AIInterviewAnswer eval = aiInterviewerService.evaluateSingleAnswer(q, jobRole, ansText);
                evaluatedAnswers.add(eval);

                System.out.printf("-> AI Score  : %.2f / 100.00%n", eval.getScoreAwarded());
                System.out.println("-> Strength  : " + eval.getStrengthPoint());
                System.out.println("-> Weakness  : " + eval.getWeaknessPoint());
                System.out.println("-> Feedback  : " + eval.getAiFeedback());
            }

            AIInterviewSession completed = aiInterviewerService.completeAISession(
                    candidate.getCandidateId(), jobRole, skills, difficulty, evaluatedAnswers);
            System.out.println("\n" + completed.generateEvaluationSummary());
            printSuccess("AI Interview saved to MySQL (Session #" + completed.getSessionId() + ") and Skill Gap Analysis updated!");
        } catch (Exception e) {
            printError("AI Interview error: " + e.getMessage());
        }
    }

    private void viewAIInterviewHistory(Candidate candidate) {
        printHeader("MY AI INTERVIEW HISTORY & FEEDBACK");
        try {
            List<AIInterviewSession> sessions = aiInterviewerService.getCandidateAISessions(candidate.getCandidateId());
            if (sessions.isEmpty()) {
                System.out.println("No AI interview attempts recorded yet. Choose option 3 to start one!");
                return;
            }
            for (AIInterviewSession s : sessions) {
                System.out.printf("Session #%-3d | Role: %-18s | Skills: %-16s | Score: %6.2f/100 | Mode: %-8s | Date: %s%n",
                        s.getSessionId(), s.getJobRole(), s.getTargetSkills(),
                        s.getOverallScore() != null ? s.getOverallScore() : 0.0,
                        s.getEvaluationMode(), s.getStartedAt());
            }

            System.out.print("\nEnter Session ID to inspect full AI feedback & Q&A details (or press Enter to skip): ");
            String idInput = scanner.nextLine().trim();
            if (!idInput.isEmpty()) {
                int sessionId = Integer.parseInt(idInput);
                AIInterviewSession details = aiInterviewerService.getAISessionDetails(sessionId, candidate.getCandidateId());
                System.out.println("\n" + details.generateEvaluationSummary());
            }
        } catch (Exception e) {
            printError("Error loading AI interview history: " + e.getMessage());
        }
    }

    private void viewCandidateHistory(Candidate candidate) {
        printHeader("AI EVALUATION & MOCK INTERVIEW HISTORY");
        try {
            List<AIInterviewSession> aiSessions = aiInterviewerService.getCandidateAISessions(candidate.getCandidateId());
            List<MockInterview> mockHistory = mockInterviewService.getCandidateMockHistory(candidate.getCandidateId());

            if (aiSessions.isEmpty() && mockHistory.isEmpty()) {
                System.out.println("No AI evaluations or mock interviews recorded yet.");
                return;
            }

            if (!aiSessions.isEmpty()) {
                System.out.println("AI Interview Evaluations:");
                for (AIInterviewSession s : aiSessions) {
                    String timeStr = formatTimestamp(s.getCompletedAt() != null ? s.getCompletedAt() : s.getStartedAt());
                    System.out.printf("  AI Session #%-3d | Role: %-18s | Skills: %-18s | Score: %6.2f / 100 | Time: %s%n",
                            s.getSessionId(), safeText(s.getJobRole(), "N/A"), safeText(s.getTargetSkills(), "N/A"),
                            s.getOverallScore() != null ? s.getOverallScore() : 0.0, timeStr);
                    System.out.printf("     Engine: %-8s | Qs: %-2d | Strengths: %s%n",
                            safeText(s.getEvaluationMode(), "LOCAL_AI"), s.getTotalQuestions(),
                            truncateText(s.getStrengthsSummary(), 70));
                    System.out.printf("     Focus Areas: %s | Summary: %s%n",
                            truncateText(s.getWeaknessesSummary(), 45),
                            truncateText(s.getDetailedFeedback(), 65));
                }
                System.out.println();
            } else {
                System.out.println("AI Interview Evaluations: None recorded yet.\n");
            }

            if (!mockHistory.isEmpty()) {
                System.out.println("Mock Interview History:");
                for (MockInterview m : mockHistory) {
                    String timeStr = formatTimestamp(m.getCompletedAt() != null ? m.getCompletedAt() : m.getStartedAt());
                    System.out.printf("  Mock #%-3d       | Subject: %-14s | Diff: %-6s | Qs: %-2d | Score: %6.2f / 100 | Time: %s%n",
                            m.getMockInterviewId(), safeText(m.getSubject(), "General"),
                            safeText(m.getDifficulty(), "ALL"), m.getTotalQuestions(),
                            m.getOverallScore() != null ? m.getOverallScore() : 0.0, timeStr);
                }
            } else {
                System.out.println("Mock Interview History: None recorded yet.");
            }

            System.out.print("\nInspect full report - enter 'AI <id>', 'MOCK <id>', 'ALL', or press Enter to skip: ");
            String ans = scanner.nextLine().trim();
            if ("ALL".equalsIgnoreCase(ans)) {
                for (AIInterviewSession s : aiSessions) {
                    AIInterviewSession full = aiInterviewerService.getAISessionDetails(s.getSessionId(), candidate.getCandidateId());
                    System.out.println("\n" + full.generateEvaluationSummary());
                }
                for (MockInterview m : mockHistory) {
                    MockInterview full = mockInterviewService.getMockInterviewDetails(m.getMockInterviewId(), candidate.getCandidateId());
                    System.out.println("\n" + full.generateEvaluationSummary());
                }
            } else if (!ans.isEmpty()) {
                String upper = ans.toUpperCase();
                if (upper.startsWith("AI")) {
                    Integer id = InputValidator.parseInteger(ans.substring(2).replace(":", "").trim());
                    if (id == null) {
                        printError("Invalid AI session ID.");
                    } else {
                        AIInterviewSession full = aiInterviewerService.getAISessionDetails(id, candidate.getCandidateId());
                        System.out.println("\n" + full.generateEvaluationSummary());
                    }
                } else if (upper.startsWith("MOCK")) {
                    Integer id = InputValidator.parseInteger(ans.substring(4).replace(":", "").trim());
                    if (id == null) {
                        printError("Invalid Mock session ID.");
                    } else {
                        MockInterview full = mockInterviewService.getMockInterviewDetails(id, candidate.getCandidateId());
                        System.out.println("\n" + full.generateEvaluationSummary());
                    }
                } else {
                    Integer id = InputValidator.parseInteger(ans);
                    if (id == null) {
                        printError("Enter 'AI <id>', 'MOCK <id>', 'ALL', or press Enter.");
                    } else {
                        boolean found = false;
                        for (AIInterviewSession s : aiSessions) {
                            if (s.getSessionId() == id) {
                                System.out.println("\n" + aiInterviewerService.getAISessionDetails(id, candidate.getCandidateId()).generateEvaluationSummary());
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            for (MockInterview m : mockHistory) {
                                if (m.getMockInterviewId() == id) {
                                    System.out.println("\n" + mockInterviewService.getMockInterviewDetails(id, candidate.getCandidateId()).generateEvaluationSummary());
                                    found = true;
                                    break;
                                }
                            }
                        }
                        if (!found) {
                            System.out.println("No AI evaluation or mock interview found with ID #" + id + ".");
                        }
                    }
                }
            }
        } catch (Exception e) {
            printError("Error: " + e.getMessage());
        }
    }

    private void viewCandidatePerformanceReport(Candidate candidate) {
        try {
            CandidateStatistics stats = candidateService.getPerformanceStatistics(candidate.getCandidateId());
            System.out.println(stats.toFormattedReport());
        } catch (SQLException e) {
            printError("Failed to generate performance report: " + e.getMessage());
        }
    }

    private void viewAndApplyPlacementDrives(Candidate candidate) {
        printHeader("CAMPUS PLACEMENT DRIVES & ELIGIBILITY EVALUATION");
        try {
            List<PlacementDrive> drives = candidateService.getAvailablePlacementDrives();
            if (drives.isEmpty()) {
                System.out.println("No placement drives available right now.");
                return;
            }

            System.out.printf("Your Academic Profile: CGPA %.2f | Department: %s%n%n",
                    candidate.getCgpa(), candidate.getDepartment());

            for (PlacementDrive d : drives) {
                // Evaluated dynamically via Eligible interface
                boolean eligible = d.isEligible(candidate);
                String eligibleTag = eligible ? "[ELIGIBLE - YOU CAN APPLY]" : "[NOT ELIGIBLE]";
                System.out.printf("Drive #%-2d: %-35s | Company: %-18s | Min CGPA: %4.2f | Dept: %-15s | Status: %-6s | %s%n",
                        d.getDriveId(), d.getDriveName(), d.getCompanyName(), d.getEligibilityCgpa(),
                        d.getEligibleDepartment(), d.getStatus(), eligibleTag);
            }

            System.out.print("\nEnter Drive ID to submit application (or 0 to cancel): ");
            int driveId = Integer.parseInt(scanner.nextLine().trim());
            if (driveId > 0) {
                Application app = candidateService.applyToDrive(candidate.getCandidateId(), driveId);
                printSuccess("Application #" + app.getApplicationId() + " submitted successfully! Status: " + app.getApplicationStatus());
            }

        } catch (Exception e) {
            printError("Application error: " + e.getMessage());
        }
    }

    private void viewMyApplications(Candidate candidate) {
        printHeader("MY PLACEMENT DRIVE APPLICATIONS");
        try {
            List<Application> list = candidateService.getMyApplications(candidate.getCandidateId());
            if (list.isEmpty()) {
                System.out.println("You have not applied to any placement drives yet.");
                return;
            }
            for (Application a : list) {
                System.out.printf("App #%-3d | Drive: %-35s | Applied Date: %s | Status: %s%n",
                        a.getApplicationId(), a.getDriveName(), a.getApplicationDate(), a.getApplicationStatus());
            }
        } catch (SQLException e) {
            printError("Error: " + e.getMessage());
        }
    }

    private void startMockInterview(Candidate candidate) {
        printHeader("MOCK INTERVIEW MODE (SELF-PRACTICE)");
        try {
            List<String> subjects = mockInterviewService.getAvailableSubjects();
            if (subjects.isEmpty()) {
                System.out.println("No practice questions found in the Question Bank.");
                return;
            }

            System.out.println("Available Subjects:");
            for (int i = 0; i < subjects.size(); i++) {
                System.out.printf("  %d. %s%n", i + 1, subjects.get(i));
            }
            System.out.print("Select Subject (number or name): ");
            String subjInput = scanner.nextLine().trim();
            String selectedSubject = subjInput;
            Integer subjIdx = InputValidator.parseInteger(subjInput);
            if (subjIdx != null && subjIdx >= 1 && subjIdx <= subjects.size()) {
                selectedSubject = subjects.get(subjIdx - 1);
            }

            System.out.print("Select Difficulty (ALL | EASY | MEDIUM | HARD) [default ALL]: ");
            String diffInput = scanner.nextLine().trim().toUpperCase();
            if (diffInput.isEmpty()) {
                diffInput = "ALL";
            }

            List<Question> questions = mockInterviewService.getPracticeQuestions(selectedSubject, diffInput, 5);
            if (questions.isEmpty()) {
                printError("No questions found for Subject '" + selectedSubject + "' with Difficulty '" + diffInput + "'.");
                return;
            }

            System.out.println("\nStarting Mock Interview in [" + selectedSubject + "] (" + questions.size() + " questions).");
            System.out.println("Type your answer for each question and press [ENTER].\n");

            List<MockInterviewAnswer> answers = new ArrayList<>();
            int qNum = 1;
            for (Question q : questions) {
                System.out.println("--------------------------------------------------------------");
                System.out.printf("Question %d/%d [%s | %s]:%n", qNum++, questions.size(), q.getDifficulty(), q.getSpecialization());
                System.out.println(q.getQuestionText());
                System.out.print("\nYour Answer: ");
                String ansText = scanner.nextLine();

                MockInterviewAnswer evaluated = mockInterviewService.evaluateAnswer(q, ansText);
                answers.add(evaluated);

                System.out.printf("-> Score: %.2f / 100.00 | %s%n", evaluated.getScoreAwarded(), evaluated.getEvaluationNotes());
                if (q.getSampleAnswer() != null && !q.getSampleAnswer().isEmpty()) {
                    System.out.println("-> Model Answer: " + q.getSampleAnswer());
                }
            }

            MockInterview completed = mockInterviewService.completeMockInterview(
                    candidate.getCandidateId(), selectedSubject, diffInput, answers);
            System.out.println("\n" + completed.generateEvaluationSummary());
            printSuccess("Mock interview saved to your history (Session #" + completed.getMockInterviewId() + ").");
        } catch (Exception e) {
            printError("Mock interview error: " + e.getMessage());
        }
    }

    private void viewMockInterviewHistory(Candidate candidate) {
        printHeader("MY MOCK INTERVIEW HISTORY");
        try {
            List<MockInterview> history = mockInterviewService.getCandidateMockHistory(candidate.getCandidateId());
            if (history.isEmpty()) {
                System.out.println("You have not completed any mock interviews yet.");
                return;
            }
            for (MockInterview m : history) {
                System.out.printf("Session #%-3d | Subject: %-12s | Difficulty: %-6s | Qs: %-2d | Score: %6.2f/100 | Date: %s%n",
                        m.getMockInterviewId(), m.getSubject(), m.getDifficulty(),
                        m.getTotalQuestions(), m.getOverallScore() != null ? m.getOverallScore() : 0.0,
                        m.getStartedAt());
            }

            System.out.print("\nInspect detailed Q&A breakdown for a Session ID (or press Enter to skip): ");
            String idInput = scanner.nextLine().trim();
            if (!idInput.isEmpty()) {
                int sessionId = Integer.parseInt(idInput);
                MockInterview details = mockInterviewService.getMockInterviewDetails(sessionId, candidate.getCandidateId());
                System.out.println("\n" + details.generateEvaluationSummary());
            }
        } catch (Exception e) {
            printError("Error loading mock history: " + e.getMessage());
        }
    }

    private void viewCandidateSkillGapReport(Candidate candidate) {
        try {
            SkillGapReport report = skillGapService.analyzeCandidateSkillGaps(candidate.getCandidateId());
            System.out.println("\n" + report.toFormattedReport());
        } catch (SQLException e) {
            printError("Failed to generate skill gap analysis: " + e.getMessage());
        }
    }

    // ==================== ADMIN DASHBOARD ====================

    private void adminDashboard(Admin admin) {
        boolean active = true;
        while (active) {
            printHeader("ADMINISTRATOR CONTROL PANEL");
            System.out.println("1.  View All Registered Users & Roles");
            System.out.println("2.  Activate / Deactivate User Account");
            System.out.println("3.  View All Candidates");
            System.out.println("4.  Manage AI & Interview Question Bank");
            System.out.println("5.  View All AI Interview Sessions & Feedback");
            System.out.println("6.  View Historical Interview Feedback Records");
            System.out.println("7.  Manage Placement Drives & Companies");
            System.out.println("8.  View Student Placement Applications");
            System.out.println("9.  View Global System Analytics");
            System.out.println("10. Logout");
            System.out.print("\nEnter your choice (1-10): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    viewAllUsers();
                    break;
                case "2":
                    toggleUserStatus();
                    break;
                case "3":
                    viewAllCandidates();
                    break;
                case "4":
                    manageQuestionBank(admin);
                    break;
                case "5":
                    viewAllAISessionsAdmin();
                    break;
                case "6":
                    viewAllFeedbackAdmin();
                    break;
                case "7":
                    managePlacementDrives();
                    break;
                case "8":
                    viewAllApplicationsAdmin();
                    break;
                case "9":
                    viewSystemStatistics();
                    break;
                case "10":
                    printSuccess("Logging out from Admin panel...");
                    active = false;
                    break;
                default:
                    printError("Invalid option.");
            }
            if (active) pauseForEnter();
        }
    }

    private void viewAllUsers() {
        printHeader("ALL REGISTERED USERS");
        try {
            List<User> list = adminService.getAllUsers();
            for (User u : list) {
                System.out.printf("User #%-3d | Name: %-22s | Email: %-28s | Role: %-11s | Status: %s%n",
                        u.getUserId(), u.getName(), u.getEmail(), u.getRole(), u.getStatus());
            }
        } catch (SQLException e) {
            printError("Error: " + e.getMessage());
        }
    }

    private void toggleUserStatus() {
        printHeader("ACTIVATE / DEACTIVATE USER");
        viewAllUsers();
        System.out.print("\nEnter User ID to update: ");
        try {
            int uid = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter New Status (1. ACTIVE | 2. INACTIVE): ");
            String stChoice = scanner.nextLine().trim();
            String status = "2".equals(stChoice) ? "INACTIVE" : "ACTIVE";

            adminService.toggleUserStatus(uid, status);
            printSuccess("User #" + uid + " status updated to " + status + ".");
        } catch (Exception e) {
            printError("Operation failed: " + e.getMessage());
        }
    }

    private void viewAllCandidates() {
        printHeader("ALL CANDIDATES");
        try {
            List<Candidate> list = adminService.getAllCandidates();
            for (Candidate c : list) {
                System.out.printf("Candidate #%-3d | %-20s | Student ID: %-10s | Dept: %-18s | CGPA: %4.2f | Spec: %s%n",
                        c.getCandidateId(), c.getName(), c.getStudentId(), c.getDepartment(), c.getCgpa(), c.getSpecialization());
            }
        } catch (SQLException e) {
            printError("Error: " + e.getMessage());
        }
    }

    private void viewAllAISessionsAdmin() {
        printHeader("ALL AI INTERVIEW SESSIONS (ADMIN VIEW)");
        try {
            List<AIInterviewSession> sessions = adminService.getAllAISessions();
            if (sessions.isEmpty()) {
                System.out.println("No AI interview sessions recorded yet.");
                return;
            }
            System.out.println("Total AI Sessions: " + sessions.size());
            for (AIInterviewSession s : sessions) {
                System.out.printf("Session #%-3d | Candidate: %-18s | Role: %-18s | Skills: %-14s | Score: %6.2f | Mode: %s%n",
                        s.getSessionId(), s.getCandidateName(), s.getJobRole(), s.getTargetSkills(),
                        s.getOverallScore() != null ? s.getOverallScore() : 0.0, s.getEvaluationMode());
            }

            System.out.print("\nEnter Session ID for full AI report (or press Enter to skip): ");
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                int sid = Integer.parseInt(input);
                AIInterviewSession details = adminService.getAISessionDetails(sid);
                if (details != null) {
                    System.out.println("\n" + details.generateEvaluationSummary());
                } else {
                    printError("AI Session #" + sid + " not found.");
                }
            }
        } catch (Exception e) {
            printError("Error loading AI sessions: " + e.getMessage());
        }
    }

    private void manageQuestionBank(Admin admin) {
        printHeader("MANAGE AI & INTERVIEW QUESTION BANK");
        System.out.println("1. View All Questions");
        System.out.println("2. Add New Question");
        System.out.println("3. Delete Question");
        System.out.print("Enter choice (1-3): ");
        String ch = scanner.nextLine().trim();

        try {
            if ("1".equals(ch)) {
                List<Question> list = adminService.getAllQuestions();
                for (Question q : list) {
                    System.out.printf("[#%-2d | %-9s | %-18s | %-8s | %-6s] %s%n",
                            q.getQuestionId(), q.getCategory(), q.getJobRole(), q.getSubject(),
                            q.getDifficulty(), q.getQuestionText());
                }
            } else if ("2".equals(ch)) {
                System.out.print("Category (1. TECHNICAL | 2. HR): ");
                String catChoice = scanner.nextLine().trim();
                String category = "2".equals(catChoice) ? "HR" : "TECHNICAL";

                System.out.print("Difficulty (EASY | MEDIUM | HARD): ");
                String diff = scanner.nextLine().trim();

                System.out.print("Target Job Role (e.g. Backend Developer, Software Engineer) [default Software Engineer]: ");
                String jobRole = scanner.nextLine().trim();
                if (jobRole.isEmpty()) jobRole = "Software Engineer";

                System.out.print("Specialization / Topic: ");
                String spec = scanner.nextLine().trim();

                System.out.print("Skill / Subject (e.g., Java, SQL, DSA, OOP, HR) [default General]: ");
                String subject = scanner.nextLine().trim();
                if (subject.isEmpty()) subject = "General";

                System.out.print("Question Text: ");
                String text = scanner.nextLine().trim();

                System.out.print("Expected Keywords (comma-separated, for AI evaluation): ");
                String keywords = scanner.nextLine().trim();

                System.out.print("Sample/Model Answer (optional): ");
                String sampleAns = scanner.nextLine().trim();

                Question q = adminService.addQuestion(text, category, diff, spec, subject, jobRole,
                        keywords.isEmpty() ? null : keywords,
                        sampleAns.isEmpty() ? null : sampleAns,
                        admin.getUserId());
                printSuccess("Question #" + q.getQuestionId() + " added successfully!");
            } else if ("3".equals(ch)) {
                System.out.print("Enter Question ID to delete: ");
                int qid = Integer.parseInt(scanner.nextLine().trim());
                adminService.deleteQuestion(qid);
                printSuccess("Question #" + qid + " deleted.");
            }
        } catch (Exception e) {
            printError("Operation failed: " + e.getMessage());
        }
    }

    private void viewAllInterviewsAdmin() {
        printHeader("SYSTEM INTERVIEWS & REQUESTS");
        try {
            List<Interview> list = adminService.getAllInterviews();
            System.out.println("Total Interviews Recorded: " + list.size());
            for (Interview inv : list) {
                String scoreDisplay = inv.getOverallScore() != null ? String.format("%.2f", inv.getOverallScore()) : "Pending";
                System.out.printf("Interview #%-3d | Date: %s %s | Candidate: %-18s | Interviewer: %-18s | Type: %-9s | Status: %-9s | Score: %s%n",
                        inv.getInterviewId(), inv.getInterviewDate(), inv.getInterviewTime(),
                        inv.getCandidateName(), inv.getInterviewerName(), inv.getInterviewType(),
                        inv.getInterviewStatus(), scoreDisplay);
            }
        } catch (SQLException e) {
            printError("Error: " + e.getMessage());
        }
    }

    private void managePlacementDrives() {
        printHeader("MANAGE PLACEMENT DRIVES & COMPANIES");
        System.out.println("1. View All Companies");
        System.out.println("2. Add New Company");
        System.out.println("3. View All Placement Drives");
        System.out.println("4. Create New Placement Drive");
        System.out.print("Enter choice (1-4): ");
        String ch = scanner.nextLine().trim();

        try {
            if ("1".equals(ch)) {
                List<Company> list = adminService.getAllCompanies();
                for (Company c : list) {
                    System.out.printf("Company #%-2d | %-25s | Industry: %-20s | Location: %s%n",
                            c.getCompanyId(), c.getCompanyName(), c.getIndustry(), c.getLocation());
                }
            } else if ("2".equals(ch)) {
                System.out.print("Company Name: ");
                String name = scanner.nextLine().trim();
                System.out.print("Industry: ");
                String ind = scanner.nextLine().trim();
                System.out.print("Location: ");
                String loc = scanner.nextLine().trim();
                Company c = adminService.addCompany(name, ind, loc);
                printSuccess("Company '" + c.getCompanyName() + "' registered (ID: " + c.getCompanyId() + ").");
            } else if ("3".equals(ch)) {
                List<PlacementDrive> list = adminService.getAllPlacementDrives();
                for (PlacementDrive d : list) {
                    System.out.printf("Drive #%-2d | %-35s | Company: %-20s | Min CGPA: %4.2f | Dept: %-15s | Status: %s%n",
                            d.getDriveId(), d.getDriveName(), d.getCompanyName(),
                            d.getEligibilityCgpa(), d.getEligibleDepartment(), d.getStatus());
                }
            } else if ("4".equals(ch)) {
                System.out.print("Company ID: ");
                int cid = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Drive Name: ");
                String name = scanner.nextLine().trim();
                System.out.print("Minimum Eligibility CGPA (0.00-10.00): ");
                double cgpa = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("Eligible Department (e.g. Computer Science or 'All Engineering'): ");
                String dept = scanner.nextLine().trim();
                System.out.print("Application Deadline (YYYY-MM-DD): ");
                LocalDate dl = InputValidator.parseDate(scanner.nextLine().trim());

                PlacementDrive drive = adminService.createPlacementDrive(cid, name, cgpa, dept, dl);
                printSuccess("Placement Drive #" + drive.getDriveId() + " created successfully!");
            }
        } catch (Exception e) {
            printError("Operation failed: " + e.getMessage());
        }
    }

    private void viewAllApplicationsAdmin() {
        printHeader("STUDENT PLACEMENT APPLICATIONS");
        try {
            List<Application> list = adminService.getAllApplications();
            if (list.isEmpty()) {
                System.out.println("No student placement applications recorded.");
                return;
            }
            for (Application a : list) {
                System.out.printf("App #%-3d | Candidate: %-20s | Drive: %-35s | Date: %s | Status: %s%n",
                        a.getApplicationId(), a.getCandidateName(), a.getDriveName(), a.getApplicationDate(), a.getApplicationStatus());
            }

            System.out.print("\nDo you want to update an application status? (y/n): ");
            String ans = scanner.nextLine().trim();
            if ("y".equalsIgnoreCase(ans)) {
                System.out.print("Enter Application ID: ");
                int aid = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("New Status (SHORTLISTED | SELECTED | REJECTED): ");
                String st = scanner.nextLine().trim();
                adminService.updateApplicationStatus(aid, st);
                printSuccess("Application #" + aid + " status updated to " + st + ".");
            }
        } catch (Exception e) {
            printError("Error: " + e.getMessage());
        }
    }

    private void viewSystemStatistics() {
        try {
            SystemStatistics stats = adminService.getSystemStatistics();
            System.out.println(stats.toFormattedReport());
        } catch (SQLException e) {
            printError("Error generating system analytics: " + e.getMessage());
        }
    }

    private void viewAllFeedbackAdmin() {
        printHeader("INTERVIEW FEEDBACK RECORDS (ADMIN VIEW)");
        try {
            System.out.print("Filter by Candidate ID (or press Enter to view ALL): ");
            String candInput = scanner.nextLine().trim();
            List<InterviewFeedback> records;
            if (candInput.isEmpty()) {
                records = adminService.getAllFeedbackRecords();
            } else {
                int cid = Integer.parseInt(candInput);
                records = adminService.getFeedbackByCandidate(cid);
            }

            if (records.isEmpty()) {
                System.out.println("No feedback records found.");
                return;
            }
            System.out.println("Total Feedback Records: " + records.size() + "\n");
            for (InterviewFeedback fb : records) {
                System.out.println(fb.toFormattedReport());
            }
        } catch (Exception e) {
            printError("Error fetching feedback records: " + e.getMessage());
        }
    }

    // ==================== MILESTONE 2: COLLECTIONS DEMO ====================

    private void runCollectionsDemo() {
        printHeader("MILESTONE 2: JAVA COLLECTIONS IN-MEMORY ANALYTICS DEMO");
        try {
            List<Candidate> candidates = candidateService.getProfile(1) != null ?
                    adminService.getAllCandidates() : new ArrayList<>();
            List<Interviewer> interviewers = adminService.getAllInterviewers();
            List<Interview> interviews = adminService.getAllInterviews();

            collectionManager.syncData(candidates, interviewers, interviews);

            System.out.println("[COLLECTIONS SYNCED] Loaded from MySQL into in-memory Collections:");
            System.out.println("  - ArrayList<Candidate>    : " + collectionManager.getCandidateList().size() + " items");
            System.out.println("  - ArrayList<Interviewer>  : " + collectionManager.getInterviewerList().size() + " items");
            System.out.println("  - ArrayList<Interview>    : " + collectionManager.getInterviewList().size() + " items");

            System.out.println("\n1. Comparator Sorting: Candidates by CGPA (Descending):");
            List<Candidate> byCgpa = collectionManager.sortCandidatesByCgpaDescending();
            for (Candidate c : byCgpa) {
                System.out.printf("   * CGPA %4.2f | %-20s | %s%n", c.getCgpa(), c.getName(), c.getDepartment());
            }

            System.out.println("\n2. Comparator Sorting: Candidates by Name (Alphabetical):");
            List<Candidate> byName = collectionManager.sortCandidatesByName();
            for (Candidate c : byName) {
                System.out.printf("   * %-20s | Student ID: %s | CGPA: %4.2f%n", c.getName(), c.getStudentId(), c.getCgpa());
            }

            System.out.println("\n3. Filtering by Department ('Computer Science') using Enhanced For-Loop:");
            List<Candidate> csCandidates = collectionManager.filterCandidatesByDepartment("Computer Science");
            for (Candidate c : csCandidates) {
                System.out.printf("   * %-20s | Spec: %s%n", c.getName(), c.getSpecialization());
            }

            System.out.println("\n4. Top Candidates by Average Interview Score (Collection Analytics):");
            List<Map.Entry<Candidate, Double>> top = collectionManager.getTopFiveCandidatesByScore();
            if (top.isEmpty()) {
                System.out.println("   No completed interview scores found in collection.");
            } else {
                int rank = 1;
                for (Map.Entry<Candidate, Double> entry : top) {
                    System.out.printf("   Rank #%d: %-20s | Average Score: %5.2f / 100.00 | CGPA: %4.2f%n",
                            rank++, entry.getKey().getName(), entry.getValue(), entry.getKey().getCgpa());
                }
            }

            System.out.println("\n5. Fast O(1) HashMap Lookup Demonstration:");
            if (!candidates.isEmpty()) {
                int testId = candidates.get(0).getCandidateId();
                Candidate cached = collectionManager.findCandidateById(testId);
                System.out.println("   Looked up Candidate ID " + testId + " from HashMap -> " + cached);
            }

            System.out.println("\n6. HashSet Duplicate Prevention Demonstration:");
            String testEmail = "pbudhiraja791@gmail.com";
            System.out.println("   Checking if '" + testEmail + "' exists in HashSet: " +
                    collectionManager.isEmailRegistered(testEmail));

        } catch (SQLException e) {
            printError("Collections demo database fetch failed: " + e.getMessage());
        }
    }

    private void testDb() {
        printHeader("DATABASE CONNECTIVITY TEST");
        System.out.println("Testing MySQL connection to: " + DBConnection.getDbUrl());
        System.out.println("User: " + DBConnection.getDbUser());
        boolean ok = DBConnection.testConnection();
        if (ok) {
            printSuccess("Connection established successfully! MySQL database is reachable.");
        } else {
            printError("Connection FAILED: Access denied or database not reachable.");
            System.out.print("\nWould you like to enter / update your MySQL root password now? (y/n): ");
            String ans = scanner.nextLine().trim();
            if ("y".equalsIgnoreCase(ans)) {
                System.out.print("Enter MySQL root password: ");
                String newPass = scanner.nextLine().trim();
                DBConnection.saveConfiguration(DBConnection.getDbUrl(), DBConnection.getDbUser(), newPass);
                System.out.println("\nRetesting connection with new password...");
                if (DBConnection.testConnection()) {
                    printSuccess("Connection established successfully! Credentials saved.");
                } else {
                    printError("Connection still failed. Ensure MySQL service is running and 'interviewhub_db' database is imported.");
                }
            }
        }
    }

    // ==================== UI HELPERS ====================

    private static final DateTimeFormatter TS_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String formatTimestamp(Timestamp ts) {
        if (ts == null) return "N/A";
        return ts.toLocalDateTime().format(TS_FORMATTER);
    }

    private String safeText(String val, String fallback) {
        return (val == null || val.trim().isEmpty()) ? fallback : val.trim();
    }

    private String truncateText(String val, int maxLen) {
        if (val == null || val.trim().isEmpty()) return "N/A";
        String clean = val.trim().replaceAll("\\s+", " ");
        if (clean.length() <= maxLen) return clean;
        return clean.substring(0, Math.max(0, maxLen - 3)) + "...";
    }

    private void printHeader(String title) {
        System.out.println("\n==============================================================");
        System.out.println("  " + title);
        System.out.println("==============================================================");
    }

    private void printSuccess(String msg) {
        System.out.println("[SUCCESS] " + msg);
    }

    private void printError(String msg) {
        System.out.println("[ERROR] " + msg);
    }

    private void pauseForEnter() {
        System.out.print("\nPress [ENTER] to continue...");
        scanner.nextLine();
    }
}
