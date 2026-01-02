package com.sarthakab.jobportal;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sarthakab.jobportal.model.Application;
import com.sarthakab.jobportal.model.EmployerRequest;
import com.sarthakab.jobportal.model.JobPost;
import com.sarthakab.jobportal.model.QuizAttempt;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.ApplicationRepository;
import com.sarthakab.jobportal.repository.EmployerRequestRepository;
import com.sarthakab.jobportal.repository.JobRepo;
import com.sarthakab.jobportal.repository.QuizAttemptRepository;
import com.sarthakab.jobportal.repository.UserRepository;

@Controller
@RequestMapping("/admin")
public class AdminModerationController {

    private final EmployerRequestRepository employerRequests;
    private final JobRepo jobRepo;
    private final UserRepository users;
    private final ApplicationRepository applications;
    private final QuizAttemptRepository quizAttempts;

    public AdminModerationController(
            EmployerRequestRepository employerRequests,
            JobRepo jobRepo,
            UserRepository users,
            ApplicationRepository applications,
            QuizAttemptRepository quizAttempts) {
        this.employerRequests = employerRequests;
        this.jobRepo = jobRepo;
        this.users = users;
        this.applications = applications;
        this.quizAttempts = quizAttempts;
    }

    /**
     * Company Verification Page
     * Shows all employer verification requests with their status
     */
    @GetMapping("/company-verification")
    public String companyVerification(
            @RequestParam(value = "status", required = false) String statusFilter,
            Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        List<EmployerRequest> allRequests = employerRequests.findAll();
        
        // Filter by status if provided
        if (statusFilter != null && !statusFilter.isEmpty()) {
            try {
                EmployerRequest.Status status = EmployerRequest.Status.valueOf(statusFilter.toUpperCase());
                allRequests = allRequests.stream()
                    .filter(req -> req.getStatus() == status)
                    .collect(Collectors.toList());
            } catch (IllegalArgumentException e) {
                // Invalid status, show all
            }
        }
        
        // Sort by creation date (newest first)
        allRequests = allRequests.stream()
            .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .collect(Collectors.toList());
        
        // Count by status
        long pendingCount = employerRequests.countByStatus(EmployerRequest.Status.PENDING);
        long approvedCount = employerRequests.countByStatus(EmployerRequest.Status.APPROVED);
        long rejectedCount = employerRequests.countByStatus(EmployerRequest.Status.REJECTED);
        
        model.addAttribute("requests", allRequests);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("approvedCount", approvedCount);
        model.addAttribute("rejectedCount", rejectedCount);
        model.addAttribute("statusFilter", statusFilter);
        
        return "admin_company_verification";
    }

    /**
     * Flagged Job Posts Page
     * Shows jobs that need moderation (for now, we'll show all jobs with a flag option)
     */
    @GetMapping("/flagged-jobs")
    public String flaggedJobs(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        // Get all jobs - in a real system, we'd filter by flagged=true
        // For now, we'll show all jobs and allow admin to flag/unflag them
        List<JobPost> allJobs = jobRepo.findAll();
        
        // Sort by postId descending (newest first)
        allJobs = allJobs.stream()
            .sorted((a, b) -> b.getPostId().compareTo(a.getPostId()))
            .collect(Collectors.toList());
        
        // Count applications per job
        Map<Integer, Long> applicationCounts = new HashMap<>();
        long totalApplications = 0;
        for (JobPost job : allJobs) {
            long count = applications.countByJobPostId(job.getPostId());
            applicationCounts.put(job.getPostId(), count);
            totalApplications += count;
        }
        
        model.addAttribute("jobs", allJobs);
        model.addAttribute("applicationCounts", applicationCounts);
        model.addAttribute("totalJobs", allJobs.size());
        model.addAttribute("totalApplications", totalApplications);
        
        return "admin_flagged_jobs";
    }

    /**
     * Reports/Analytics Page
     * Shows platform statistics and analytics
     */
    @GetMapping("/reports")
    public String reports(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        // User Statistics
        long totalUsers = users.count();
        long totalEmployers = users.countByRoles_Name("ROLE_EMPLOYER");
        long totalRegularUsers = totalUsers - totalEmployers - 1; // Subtract 1 for admin
        
        // Job Statistics
        long totalJobs = jobRepo.count();
        long totalApplications = applications.count();
        
        // Application Status Breakdown
        long appliedCount = applications.countByStatus(Application.Status.APPLIED);
        long shortlistedCount = applications.countByStatus(Application.Status.SHORTLISTED);
        long interviewCount = applications.countByStatus(Application.Status.INTERVIEW);
        long hiredCount = applications.countByStatus(Application.Status.HIRED);
        long rejectedCount = applications.countByStatus(Application.Status.REJECTED);
        
        // Verification Statistics
        long pendingVerifications = employerRequests.countByStatus(EmployerRequest.Status.PENDING);
        long approvedVerifications = employerRequests.countByStatus(EmployerRequest.Status.APPROVED);
        long rejectedVerifications = employerRequests.countByStatus(EmployerRequest.Status.REJECTED);
        
        // Quiz Statistics
        long totalQuizAttempts = quizAttempts.count();
        List<QuizAttempt> allAttempts = quizAttempts.findAll();
        double avgQuizScore = 0.0;
        if (!allAttempts.isEmpty()) {
            avgQuizScore = allAttempts.stream()
                .mapToInt(QuizAttempt::getScore)
                .average()
                .orElse(0.0);
        }
        long passedQuizzes = allAttempts.stream()
            .filter(a -> a.getScore() != null && a.getScore() >= 60)
            .count();
        
        // Recent Activity (last 7 days)
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        long recentUsers = users.findAll().stream()
            .filter(u -> u.getEmail() != null) // Basic check - in real system, track registration date
            .count(); // Simplified - would need createdAt field in User
        
        long recentJobs = jobRepo.findAll().stream()
            .count(); // Simplified - would need createdAt field in JobPost
        
        // Growth Metrics (simplified - would need date tracking)
        double applicationRate = totalJobs > 0 ? (double) totalApplications / totalJobs : 0.0;
        double hireRate = totalApplications > 0 ? (double) hiredCount / totalApplications * 100 : 0.0;
        double passRate = totalQuizAttempts > 0 ? (double) passedQuizzes / totalQuizAttempts * 100 : 0.0;
        
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalEmployers", totalEmployers);
        model.addAttribute("totalRegularUsers", totalRegularUsers);
        model.addAttribute("totalJobs", totalJobs);
        model.addAttribute("totalApplications", totalApplications);
        model.addAttribute("appliedCount", appliedCount);
        model.addAttribute("shortlistedCount", shortlistedCount);
        model.addAttribute("interviewCount", interviewCount);
        model.addAttribute("hiredCount", hiredCount);
        model.addAttribute("rejectedCount", rejectedCount);
        model.addAttribute("pendingVerifications", pendingVerifications);
        model.addAttribute("approvedVerifications", approvedVerifications);
        model.addAttribute("rejectedVerifications", rejectedVerifications);
        model.addAttribute("totalQuizAttempts", totalQuizAttempts);
        model.addAttribute("avgQuizScore", Math.round(avgQuizScore * 100.0) / 100.0);
        model.addAttribute("passedQuizzes", passedQuizzes);
        model.addAttribute("applicationRate", Math.round(applicationRate * 100.0) / 100.0);
        model.addAttribute("hireRate", Math.round(hireRate * 100.0) / 100.0);
        model.addAttribute("passRate", Math.round(passRate * 100.0) / 100.0);
        
        return "admin_reports";
    }

    /**
     * Approve Company Verification
     */
    @PostMapping("/company-verification/{id}/approve")
    public String approveVerification(@PathVariable Long id, RedirectAttributes ra) {
        EmployerRequest request = employerRequests.findById(id).orElse(null);
        if (request != null) {
            request.setStatus(EmployerRequest.Status.APPROVED);
            employerRequests.save(request);
            ra.addFlashAttribute("message", "Company verification approved successfully.");
        } else {
            ra.addFlashAttribute("message", "Verification request not found.");
        }
        return "redirect:/admin/company-verification";
    }

    /**
     * Reject Company Verification
     */
    @PostMapping("/company-verification/{id}/reject")
    public String rejectVerification(@PathVariable Long id, RedirectAttributes ra) {
        EmployerRequest request = employerRequests.findById(id).orElse(null);
        if (request != null) {
            request.setStatus(EmployerRequest.Status.REJECTED);
            employerRequests.save(request);
            ra.addFlashAttribute("message", "Company verification rejected.");
        } else {
            ra.addFlashAttribute("message", "Verification request not found.");
        }
        return "redirect:/admin/company-verification";
    }
}

