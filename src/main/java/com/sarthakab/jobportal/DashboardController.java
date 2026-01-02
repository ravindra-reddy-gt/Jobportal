package com.sarthakab.jobportal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.Collection;

import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.model.EmployerRequest;
import com.sarthakab.jobportal.model.Application;
import com.sarthakab.jobportal.model.JobPost;
import com.sarthakab.jobportal.repository.UserRepository;
import com.sarthakab.jobportal.repository.EmployerRequestRepository;
import com.sarthakab.jobportal.repository.JobRepo;
import com.sarthakab.jobportal.repository.ApplicationRepository;
import com.sarthakab.jobportal.repository.QuizAttemptRepository;
import com.sarthakab.jobportal.repository.InterviewSessionRepository;
import com.sarthakab.jobportal.service.NotificationService;
import com.sarthakab.jobportal.model.QuizAttempt;
import com.sarthakab.jobportal.model.InterviewSession;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Dashboard Controller
 * 
 * FIXED: Redirect Loop Issues
 * 1. Spring Security ensures authentication before controller is called
 * 2. Debug logging to track access
 * 3. No redirects to /login - Spring Security handles that
 */
@Controller
public class DashboardController {

    private final UserRepository users;
    private final EmployerRequestRepository employerRequests;
    private final JobRepo jobRepo;
    private final ApplicationRepository applications;
    private final QuizAttemptRepository quizAttempts;
    private final InterviewSessionRepository interviewSessions;
    private final NotificationService notificationService;
    private final com.sarthakab.jobportal.service.ChatService chatService;

    public DashboardController(UserRepository users, EmployerRequestRepository employerRequests,
                              JobRepo jobRepo, ApplicationRepository applications,
                              QuizAttemptRepository quizAttempts, InterviewSessionRepository interviewSessions,
                              NotificationService notificationService,
                              com.sarthakab.jobportal.service.ChatService chatService) {
        this.users = users;
        this.employerRequests = employerRequests;
        this.jobRepo = jobRepo;
        this.applications = applications;
        this.quizAttempts = quizAttempts;
        this.interviewSessions = interviewSessions;
        this.notificationService = notificationService;
        this.chatService = chatService;
    }

    @GetMapping({"/dashboard/user"})
    public String userDashboard(Model model) {
        System.out.println("=== Accessing /dashboard/user ===");
        
        // Spring Security ensures authentication before this method is called
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Authenticated user: " + auth.getName());
        
        User user = users.findByEmail(auth.getName()).orElse(null);
        if (user != null) {
            model.addAttribute("user", user);
            
            // Shortlisted status for conditional card display
            boolean isShortlisted = user.isShortlisted();
            model.addAttribute("isShortlisted", isShortlisted);
            System.out.println("[DashboardController] User shortlisted status: " + isShortlisted);
            
            // Application statistics
            long apps = applications.countByUser(user);
            long shortlisted = applications.countByUserAndStatus(user, Application.Status.SHORTLISTED);
            long interviews = applications.countByUserAndStatus(user, Application.Status.INTERVIEW);
            long offers = applications.countByUserAndStatus(user, Application.Status.HIRED);
            model.addAttribute("userApplications", apps);
            model.addAttribute("userShortlisted", shortlisted);
            model.addAttribute("userInterviews", interviews);
            model.addAttribute("userOffers", offers);
            
            // Fetch user's applications with job details for "My Applications" section
            List<Application> userApplications = applications.findByUser(user);
            List<Integer> jobIds = userApplications.stream()
                .map(Application::getJobPostId)
                .distinct()
                .collect(Collectors.toList());
            
            Map<Integer, JobPost> jobMap = jobIds.stream()
                .map(jobRepo::findById)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .collect(Collectors.toMap(JobPost::getPostId, job -> job));
            
            model.addAttribute("myApplications", userApplications);
            model.addAttribute("jobMap", jobMap);
            System.out.println("[DashboardController] User has " + userApplications.size() + " applications");
            
            // Get unread notification count for user
            long unreadNotificationCount = notificationService.getUnreadNotificationCount(user);
            model.addAttribute("unreadNotificationCount", unreadNotificationCount);
            System.out.println("[DashboardController] User unread notifications: " + unreadNotificationCount);
            
            // Chat status
            boolean canChatWithAdmin = chatService.canChatWithAdmin(user.getId());
            boolean canChatWithHR = chatService.canChatWithHR(user.getId());
            long unreadChatCount = chatService.countUnreadMessages(user.getId());
            model.addAttribute("canChatWithAdmin", canChatWithAdmin);
            model.addAttribute("canChatWithHR", canChatWithHR);
            model.addAttribute("unreadChatCount", unreadChatCount);
            
            // Get first admin user for chat
            var adminUsers = chatService.getAllAdminUsers();
            if (!adminUsers.isEmpty()) {
                model.addAttribute("adminUserId", adminUsers.get(0).getId());
            } else {
                model.addAttribute("adminUserId", null);
                System.out.println("[DashboardController] No admin users found for chat");
            }
            
            // Get first HR user for chat (if shortlisted)
            if (canChatWithHR) {
                var hrUsers = chatService.getAllHRUsers();
                if (!hrUsers.isEmpty()) {
                    model.addAttribute("hrUserId", hrUsers.get(0).getId());
                } else {
                    model.addAttribute("hrUserId", null);
                    System.out.println("[DashboardController] No HR users found for chat");
                }
            } else {
                model.addAttribute("hrUserId", null);
            }
        }
        
        System.out.println("Rendering dashboard_user view");
        return "dashboard_user";
    }

    @GetMapping({"/dashboard/admin"})
    public String adminDashboard(Model model) {
        System.out.println("=== Accessing /dashboard/admin ===");
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User adminUser = users.findByEmail(auth.getName()).orElse(null);
        
        long totalUsers = users.count();
        long employers = users.countByRoles_Name("ROLE_EMPLOYER");
        long activeJobs = jobRepo.count();
        long pendingVerifications = employerRequests.countByStatus(EmployerRequest.Status.PENDING);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("employers", employers);
        model.addAttribute("activeJobs", activeJobs);
        model.addAttribute("pendingVerifications", pendingVerifications);
        
        // Get all regular users for chat
        if (adminUser != null) {
            List<User> allRegularUsers = users.findAll().stream()
                .filter(user -> user.getRoles().stream().noneMatch(role -> 
                    role.getName().equals("ROLE_EMPLOYER") || role.getName().equals("ROLE_ADMIN")))
                .collect(Collectors.toList());
            model.addAttribute("allUsers", allRegularUsers);
            model.addAttribute("adminUserId", adminUser.getId());
            
            // Get unread chat count for admin
            long unreadChatCount = chatService.countUnreadMessages(adminUser.getId());
            model.addAttribute("unreadChatCount", unreadChatCount);
        }
        
        System.out.println("Rendering dashboard_admin view");
        return "dashboard_admin";
    }

    @GetMapping({"/dashboard/hr"})
    public String hrDashboard(Model model) {
        System.out.println("=== Accessing /dashboard/hr ===");
        
        // Spring Security ensures authentication before this method is called
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Authenticated user: " + auth.getName());
        
        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
        boolean hasHr = authorities.stream().anyMatch(a -> {
            String r = a.getAuthority();
            return "ROLE_EMPLOYER".equals(r) || "ROLE_ADMIN".equals(r);
        });
        
        if (!hasHr) {
            System.out.println("User does not have HR role, redirecting to /home");
            return "redirect:/home";
        }
        
        String hrEmail = auth.getName();
        System.out.println("[DashboardController] HR Email: " + hrEmail);
        
        java.util.List<com.sarthakab.jobportal.model.JobPost> mine = jobRepo.findByEmployerEmail(hrEmail);
        System.out.println("[DashboardController] Jobs found for HR: " + (mine != null ? mine.size() : 0));
        if (mine != null && !mine.isEmpty()) {
            System.out.println("[DashboardController] Job IDs: " + mine.stream()
                .map(j -> String.valueOf(j.getPostId()))
                .collect(java.util.stream.Collectors.joining(", ")));
        }
        
        long openRoles = (mine == null) ? 0 : mine.size();
        long applicants = 0;
        if (mine != null && !mine.isEmpty()) {
            java.util.List<Integer> ids = mine.stream()
                .map(com.sarthakab.jobportal.model.JobPost::getPostId)
                .toList();
            applicants = applications.countByJobPostIdIn(ids);
            System.out.println("[DashboardController] Applicants count: " + applicants);
            
            // Debug: Check all applications
            java.util.List<com.sarthakab.jobportal.model.Application> allApps = applications.findAll();
            System.out.println("[DashboardController] Total applications in DB: " + allApps.size());
            for (com.sarthakab.jobportal.model.Application app : allApps) {
                System.out.println("  - Application ID: " + app.getId() + ", JobPostId: " + app.getJobPostId() + ", User: " + (app.getUser() != null ? app.getUser().getEmail() : "null"));
            }
        } else {
            System.out.println("[DashboardController] No jobs found for HR email: " + hrEmail);
        }
        
        model.addAttribute("openRoles", openRoles);
        model.addAttribute("applicants", applicants);
        
        // Get current HR user for notification count
        User hrUser = users.findByEmail(hrEmail).orElse(null);
        if (hrUser != null) {
            long unreadNotificationCount = notificationService.getUnreadNotificationCountForHR(hrUser);
            model.addAttribute("unreadNotificationCount", unreadNotificationCount);
        } else {
            model.addAttribute("unreadNotificationCount", 0L);
        }
        
        // Candidate Performance & Status Data
        List<User> allUsers = users.findAll();
        List<Map<String, Object>> candidatePerformance = new ArrayList<>();
        
        for (User user : allUsers) {
            // Skip HR/Admin users
            if (user.getRoles().stream().anyMatch(role -> 
                role.getName().equals("ROLE_EMPLOYER") || role.getName().equals("ROLE_ADMIN"))) {
                continue;
            }
            
            Map<String, Object> candidate = new HashMap<>();
            candidate.put("userId", user.getId());
            candidate.put("userName", user.getFullName() != null ? user.getFullName() : user.getEmail());
            candidate.put("userEmail", user.getEmail());
            
            // Get Quiz Marks (latest attempt for each quiz, then average)
            List<QuizAttempt> allQuizAttempts = quizAttempts.findByUser(user);
            double quizAverage = 0.0;
            if (!allQuizAttempts.isEmpty()) {
                quizAverage = allQuizAttempts.stream()
                    .mapToInt(QuizAttempt::getScore)
                    .average()
                    .orElse(0.0);
            }
            candidate.put("quizMarks", Math.round(quizAverage * 100.0) / 100.0);
            
            // Get AI Mock Test Marks (Interview Coach average score)
            List<InterviewSession> mockSessions = interviewSessions.findByUserOrderByStartedAtDesc(user);
            double mockAverage = 0.0;
            for (InterviewSession session : mockSessions) {
                // Only count non-coding interviews (mock tests)
                if (session.getCategory() != null && !session.getCategory().toLowerCase().contains("coding")) {
                    if (session.getAverageScore() != null) {
                        mockAverage = session.getAverageScore();
                        break; // Use latest mock test
                    }
                }
            }
            candidate.put("mockTestMarks", Math.round(mockAverage * 100.0) / 100.0);
            
            // Get AI Coding Coach Marks (Coding interview average score)
            double codingAverage = 0.0;
            for (InterviewSession session : mockSessions) {
                // Only count coding interviews
                if (session.getCategory() != null && session.getCategory().toLowerCase().contains("coding")) {
                    if (session.getAverageScore() != null) {
                        codingAverage = session.getAverageScore();
                        break; // Use latest coding test
                    }
                }
            }
            candidate.put("codingCoachMarks", Math.round(codingAverage * 100.0) / 100.0);
            
            // Calculate Overall Average
            double overallAverage = 0.0;
            int count = 0;
            if (quizAverage > 0) {
                overallAverage += quizAverage;
                count++;
            }
            if (mockAverage > 0) {
                overallAverage += mockAverage;
                count++;
            }
            if (codingAverage > 0) {
                overallAverage += codingAverage;
                count++;
            }
            if (count > 0) {
                overallAverage = overallAverage / count;
            }
            candidate.put("averageScore", Math.round(overallAverage * 100.0) / 100.0);
            
            // Status: "Selected" if average >= 60%, else "Rejected"
            candidate.put("status", overallAverage >= 60.0 ? "Selected" : "Rejected");
            candidate.put("statusClass", overallAverage >= 60.0 ? "success" : "danger");
            
            candidatePerformance.add(candidate);
        }
        
        model.addAttribute("candidatePerformance", candidatePerformance);
        
        // Get shortlisted users for chat
        if (hrUser != null) {
            List<User> shortlistedUsers = chatService.getShortlistedUsers();
            model.addAttribute("shortlistedUsers", shortlistedUsers);
            model.addAttribute("hrUserId", hrUser.getId());
        }
        
        System.out.println("[DashboardController] Final counts - Open Roles: " + openRoles + ", Applicants: " + applicants);
        System.out.println("[DashboardController] Candidate Performance records: " + candidatePerformance.size());
        System.out.println("Rendering dashboard_hr view");
        return "dashboard_hr";
    }
}
