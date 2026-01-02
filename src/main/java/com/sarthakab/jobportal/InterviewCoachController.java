package com.sarthakab.jobportal;

import com.sarthakab.jobportal.model.InterviewQuestion;
import com.sarthakab.jobportal.model.InterviewSession;
import com.sarthakab.jobportal.model.JobPost;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.InterviewSessionRepository;
import com.sarthakab.jobportal.repository.JobRepo;
import com.sarthakab.jobportal.repository.UserRepository;
import com.sarthakab.jobportal.service.InterviewCoachService;
import com.sarthakab.jobportal.service.JavaCompilerService;
import com.sarthakab.jobportal.service.NotificationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/interview")
public class InterviewCoachController {

    @Autowired
    private InterviewCoachService interviewCoachService;

    @Autowired
    private InterviewSessionRepository sessionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepo jobRepo;

    @Autowired
    private JavaCompilerService javaCompilerService;

    @Autowired
    private NotificationService notificationService;

    /**
     * Show interview start page - select job or category
     */
    @GetMapping("/start")
    public String showInterviewStart(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        // Get all jobs for selection
        List<JobPost> jobs = jobRepo.findAll();
        model.addAttribute("jobs", jobs);
        model.addAttribute("user", user);

        // Check for in-progress session
        Optional<InterviewSession> inProgressSession = sessionRepository.findByUserAndStatus(user, "IN_PROGRESS");
        if (inProgressSession.isPresent()) {
            model.addAttribute("inProgressSession", inProgressSession.get());
        }

        return "interview_start";
    }

    /**
     * Start a new interview session
     */
    @PostMapping("/start")
    public String startInterview(@RequestParam(value = "jobId", required = false) Integer jobId,
                                 @RequestParam(value = "category", required = false) String category,
                                 @RequestParam(value = "jobRole", required = false) String jobRole,
                                 RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "User not found.");
            return "redirect:/login";
        }

        // Check for existing in-progress session
        Optional<InterviewSession> existingSession = sessionRepository.findByUserAndStatus(user, "IN_PROGRESS");
        if (existingSession.isPresent()) {
            redirectAttributes.addFlashAttribute("message", "You have an interview in progress. Please complete it first.");
            return "redirect:/interview/question/" + existingSession.get().getId();
        }

        // Create new session
        InterviewSession session = new InterviewSession();
        session.setUser(user);

        JobPost jobPost = null;
        if (jobId != null) {
            jobPost = jobRepo.findById(jobId).orElse(null);
            if (jobPost != null) {
                session.setJobPost(jobPost);
                session.setJobRole(jobPost.getPostProfile());
            }
        }

        if (jobRole != null && !jobRole.trim().isEmpty()) {
            session.setJobRole(jobRole);
        }

        // Save session first (to get ID)
        session = sessionRepository.save(session);

        // Generate questions
        List<InterviewQuestion> questions = interviewCoachService.generateQuestions(session, jobPost, category);
        
        // Set session on each question
        for (InterviewQuestion q : questions) {
            q.setSession(session);
        }
        
        // IMPORTANT: Modify existing collection instead of replacing it
        // This prevents Hibernate error: "collection was no longer referenced"
        session.getQuestions().clear();
        session.getQuestions().addAll(questions);
        session.setTotalQuestions(questions.size());

        // Save session with questions
        session = sessionRepository.save(session);
        
        System.out.println("[InterviewCoachController] Generated " + questions.size() + " questions, including " + 
                          questions.stream().filter(q -> "CODING".equals(q.getQuestionType())).count() + " coding questions");

        return "redirect:/interview/question/" + session.getId();
    }

    /**
     * Show current question
     */
    @GetMapping("/question/{sessionId}")
    public String showQuestion(@PathVariable Long sessionId, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        Optional<InterviewSession> sessionOpt = sessionRepository.findById(sessionId);
        if (sessionOpt.isEmpty()) {
            model.addAttribute("error", "Interview session not found.");
            return "redirect:/interview/start";
        }

        InterviewSession session = sessionOpt.get();
        if (!session.getUser().getId().equals(user.getId())) {
            model.addAttribute("error", "You don't have permission to access this session.");
            return "redirect:/interview/start";
        }

        if (!"IN_PROGRESS".equals(session.getStatus())) {
            return "redirect:/interview/feedback/" + sessionId;
        }

        // Find current question (first unanswered)
        List<InterviewQuestion> questions = session.getQuestions();
        System.out.println("[InterviewCoachController] Session has " + questions.size() + " questions");
        
        InterviewQuestion currentQuestion = questions.stream()
            .filter(q -> {
                if ("CODING".equals(q.getQuestionType())) {
                    // For coding questions, check if score is null (not yet evaluated)
                    // This means the user hasn't submitted their solution yet
                    boolean isUnanswered = q.getScore() == null;
                    System.out.println("[InterviewCoachController] Coding question " + q.getQuestionNumber() + 
                                     " - Score: " + q.getScore() + ", Unanswered: " + isUnanswered);
                    return isUnanswered;
                } else {
                    boolean isUnanswered = q.getUserAnswer() == null || q.getUserAnswer().trim().isEmpty();
                    System.out.println("[InterviewCoachController] Question " + q.getQuestionNumber() + 
                                     " - Answer: " + (q.getUserAnswer() != null ? "present" : "null") + ", Unanswered: " + isUnanswered);
                    return isUnanswered;
                }
            })
            .findFirst()
            .orElse(null);

        if (currentQuestion == null) {
            System.out.println("[InterviewCoachController] All questions answered, completing session");
            // All questions answered, complete session
            interviewCoachService.completeSession(session);
            
            // Trigger notifications for test completion
            User sessionUser = session.getUser();
            double averageScore = session.getAverageScore() != null ? session.getAverageScore() : 0.0;
            boolean isCodingTest = session.getCategory() != null && session.getCategory().toLowerCase().contains("coding");
            String testType = isCodingTest ? "Coding Test" : "Mock Test";
            
            // User notification
            if (averageScore >= 60) {
                notificationService.createNotificationForUser(
                    sessionUser,
                    "Congratulations! You have cleared the " + testType + ".",
                    "bi-award",
                    isCodingTest ? "CODING_TEST" : "MOCK_TEST",
                    session.getId()
                );
            } else {
                notificationService.createNotificationForUser(
                    sessionUser,
                    "You have not cleared the " + testType + ". Please try again.",
                    "bi-award",
                    isCodingTest ? "CODING_TEST" : "MOCK_TEST",
                    session.getId()
                );
            }
            
            // HR notification
            String userName = sessionUser.getFullName() != null ? sessionUser.getFullName() : sessionUser.getEmail();
            String role = session.getJobRole() != null ? session.getJobRole() : "the position";
            String hrMessage = averageScore >= 60
                ? userName + " cleared the " + testType + " for " + role
                : userName + " failed the " + testType + " for " + role;
            
            notificationService.createNotificationForAllHRs(
                hrMessage,
                "bi-award",
                isCodingTest ? "CODING_TEST" : "MOCK_TEST",
                session.getId()
            );
            
            System.out.println("[InterviewCoachController] Notifications sent - User: " + (averageScore >= 60 ? "cleared" : "failed") + " " + testType);
            
            return "redirect:/interview/feedback/" + sessionId;
        }
        
        System.out.println("[InterviewCoachController] Showing question " + currentQuestion.getQuestionNumber() + 
                          " of type " + currentQuestion.getQuestionType());

        model.addAttribute("session", session);
        model.addAttribute("question", currentQuestion);
        model.addAttribute("currentQuestionNumber", currentQuestion.getQuestionNumber());
        model.addAttribute("totalQuestions", session.getTotalQuestions());

        // Return different view for coding questions
        if ("CODING".equals(currentQuestion.getQuestionType())) {
            return "interview_code";
        }

        return "interview_question";
    }

    /**
     * Submit answer for current question
     */
    @PostMapping("/answer/{sessionId}/{questionId}")
    public String submitAnswer(@PathVariable Long sessionId,
                               @PathVariable Long questionId,
                               @RequestParam(value = "answer", required = false) String answer,
                               @RequestParam(value = "code", required = false) String code,
                               RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "User not found.");
            return "redirect:/login";
        }

        Optional<InterviewSession> sessionOpt = sessionRepository.findById(sessionId);
        if (sessionOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Interview session not found.");
            return "redirect:/interview/start";
        }

        InterviewSession session = sessionOpt.get();
        if (!session.getUser().getId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "You don't have permission to access this session.");
            return "redirect:/interview/start";
        }

        // Find question
        InterviewQuestion question = session.getQuestions().stream()
            .filter(q -> q.getId().equals(questionId))
            .findFirst()
            .orElse(null);

        if (question == null) {
            redirectAttributes.addFlashAttribute("error", "Question not found.");
            return "redirect:/interview/question/" + sessionId;
        }

        // Set answer or code based on question type
        if ("CODING".equals(question.getQuestionType())) {
            question.setUserCode(code);
        } else {
            question.setUserAnswer(answer);
        }

        // Evaluate answer
        interviewCoachService.evaluateAnswer(question);

        // Update session
        session.setAnsweredQuestions(session.getAnsweredQuestions() + 1);
        sessionRepository.save(session);

        // Check if all questions answered
        boolean allAnswered = session.getQuestions().stream()
            .allMatch(q -> {
                if ("CODING".equals(q.getQuestionType())) {
                    // For coding questions, check if score is not null (evaluated)
                    return q.getScore() != null;
                } else {
                    return q.getUserAnswer() != null && !q.getUserAnswer().trim().isEmpty();
                }
            });

        if (allAnswered) {
            // Complete session
            interviewCoachService.completeSession(session);
            
            // Trigger notifications for test completion
            User sessionUser = session.getUser();
            double averageScore = session.getAverageScore() != null ? session.getAverageScore() : 0.0;
            boolean isCodingTest = session.getCategory() != null && session.getCategory().toLowerCase().contains("coding");
            String testType = isCodingTest ? "Coding Test" : "Mock Test";
            
            // User notification
            if (averageScore >= 60) {
                notificationService.createNotificationForUser(
                    sessionUser,
                    "Congratulations! You have cleared the " + testType + ".",
                    "bi-award",
                    isCodingTest ? "CODING_TEST" : "MOCK_TEST",
                    session.getId()
                );
            } else {
                notificationService.createNotificationForUser(
                    sessionUser,
                    "You have not cleared the " + testType + ". Please try again.",
                    "bi-award",
                    isCodingTest ? "CODING_TEST" : "MOCK_TEST",
                    session.getId()
                );
            }
            
            // HR notification
            String userName = sessionUser.getFullName() != null ? sessionUser.getFullName() : sessionUser.getEmail();
            String role = session.getJobRole() != null ? session.getJobRole() : "the position";
            String hrMessage = averageScore >= 60
                ? userName + " cleared the " + testType + " for " + role
                : userName + " failed the " + testType + " for " + role;
            
            notificationService.createNotificationForAllHRs(
                hrMessage,
                "bi-award",
                isCodingTest ? "CODING_TEST" : "MOCK_TEST",
                session.getId()
            );
            
            System.out.println("[InterviewCoachController] Notifications sent - User: " + (averageScore >= 60 ? "cleared" : "failed") + " " + testType);
            
            return "redirect:/interview/feedback/" + sessionId;
        } else {
            // Move to next question
            return "redirect:/interview/question/" + sessionId;
        }
    }

    /**
     * Show feedback for completed interview
     */
    @GetMapping("/feedback/{sessionId}")
    public String showFeedback(@PathVariable Long sessionId, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        Optional<InterviewSession> sessionOpt = sessionRepository.findById(sessionId);
        if (sessionOpt.isEmpty()) {
            model.addAttribute("error", "Interview session not found.");
            return "redirect:/interview/start";
        }

        InterviewSession session = sessionOpt.get();
        if (!session.getUser().getId().equals(user.getId())) {
            model.addAttribute("error", "You don't have permission to access this session.");
            return "redirect:/interview/start";
        }

        model.addAttribute("session", session);
        model.addAttribute("questions", session.getQuestions());

        return "interview_feedback";
    }

    /**
     * Show interview history
     */
    @GetMapping("/history")
    public String showHistory(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        List<InterviewSession> sessions = sessionRepository.findByUserOrderByStartedAtDesc(user);
        model.addAttribute("sessions", sessions);
        model.addAttribute("user", user);

        return "interview_history";
    }

    /**
     * Run code (AJAX endpoint)
     */
    @PostMapping("/run-code")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> runCode(@RequestParam("code") String code,
                                                         @RequestParam(value = "testCases", required = false) String testCases) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            JavaCompilerService.CompilationResult result = javaCompilerService.compileAndRun(code, testCases);
            
            response.put("success", result.isSuccess());
            response.put("output", result.getOutput());
            response.put("error", result.getError());
            response.put("compilationOutput", result.getCompilationOutput());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * Show coding-only interview start page
     */
    @GetMapping("/coding/start")
    public String showCodingInterviewStart(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        // Check for existing in-progress coding session
        Optional<InterviewSession> inProgressSession = sessionRepository.findByUserAndStatus(user, "IN_PROGRESS");
        if (inProgressSession.isPresent() && "Coding Only".equals(inProgressSession.get().getCategory())) {
            model.addAttribute("inProgressSession", inProgressSession.get());
            model.addAttribute("message", "You have a coding interview in progress. Please complete it first.");
        }

        model.addAttribute("user", user);
        return "interview_coding_start";
    }

    /**
     * Start a new coding-only interview session
     */
    @PostMapping("/coding/start")
    public String startCodingInterview(@RequestParam(value = "numberOfQuestions", defaultValue = "5") Integer numberOfQuestions,
                                       RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "User not found.");
            return "redirect:/login";
        }

        // Check for existing in-progress coding session
        Optional<InterviewSession> existingSession = sessionRepository.findByUserAndStatus(user, "IN_PROGRESS");
        if (existingSession.isPresent() && "Coding Only".equals(existingSession.get().getCategory())) {
            redirectAttributes.addFlashAttribute("message", "You have a coding interview in progress. Please complete it first.");
            return "redirect:/interview/question/" + existingSession.get().getId();
        }

        // Create new session
        InterviewSession session = new InterviewSession();
        session.setUser(user);
        session.setJobRole("Coding Practice");
        session.setCategory("Coding Only");

        // Save session first (to get ID)
        session = sessionRepository.save(session);

        // Generate ONLY coding questions
        List<InterviewQuestion> questions = interviewCoachService.generateCodingOnlyQuestions(session, numberOfQuestions);
        
        // Set session on each question
        for (InterviewQuestion q : questions) {
            q.setSession(session);
        }
        
        // IMPORTANT: Modify existing collection instead of replacing it
        session.getQuestions().clear();
        session.getQuestions().addAll(questions);
        session.setTotalQuestions(questions.size());

        // Save session with questions
        session = sessionRepository.save(session);
        
        System.out.println("[InterviewCoachController] Generated " + questions.size() + " coding-only questions");

        return "redirect:/interview/question/" + session.getId();
    }
}

