package com.sarthakab.jobportal;

import org.springframework.stereotype.Controller;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.sarthakab.jobportal.model.Application;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.model.JobPost;
import com.sarthakab.jobportal.repository.ApplicationRepository;
import com.sarthakab.jobportal.repository.UserRepository;
import com.sarthakab.jobportal.repository.JobRepo;
import com.sarthakab.jobportal.service.NotificationService;
import com.sarthakab.jobportal.service.EmailService;

@Controller
public class ApplicationController {

    private final ApplicationRepository applications;
    private final UserRepository users;
    private final JobRepo jobRepo;
    private final NotificationService notificationService;
    private final EmailService emailService;

    public ApplicationController(ApplicationRepository applications, UserRepository users, 
                                JobRepo jobRepo, NotificationService notificationService,
                                EmailService emailService) {
        this.applications = applications;
        this.users = users;
        this.jobRepo = jobRepo;
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    @PostMapping("/jobs/{id}/apply")
    public String apply(@PathVariable("id") Integer jobId, RedirectAttributes ra) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            ra.addFlashAttribute("message", "Please login to apply.");
            return "redirect:/login";
        }
        User user = users.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            ra.addFlashAttribute("message", "User not found.");
            return "redirect:/viewalljobs";
        }
        // prevent duplicates
        boolean exists = applications.findByUserAndJobPostId(user, jobId).isPresent();
        if (exists) {
            ra.addFlashAttribute("message", "You have already applied to this job.");
            return "redirect:/viewalljobs";
        }
        
        // Check if user has any active application (not REJECTED)
        // Active statuses: APPLIED, SHORTLISTED, INTERVIEW, HIRED
        boolean hasActiveApplication = applications.existsByUserAndStatusNot(user, Application.Status.REJECTED);
        if (hasActiveApplication) {
            // Find the active application to show details
            java.util.List<Application> activeApps = applications.findByUserAndStatusNot(user, Application.Status.REJECTED);
            if (!activeApps.isEmpty()) {
                Application activeApp = activeApps.get(0);
                JobPost activeJob = jobRepo.findById(activeApp.getJobPostId()).orElse(null);
                String jobTitle = activeJob != null && activeJob.getPostProfile() != null 
                    ? activeJob.getPostProfile() 
                    : "another job";
                String statusMessage = "You already have an active application for \"" + jobTitle + "\" with status: " + activeApp.getStatus() + ". Please wait for HR to respond or get rejected before applying for another job.";
                ra.addFlashAttribute("message", statusMessage);
            } else {
                ra.addFlashAttribute("message", "You already have an active application. Please wait for HR to respond or get rejected before applying for another job.");
            }
            return "redirect:/viewalljobs";
        }
        
        Application app = new Application();
        app.setUser(user);
        app.setJobPostId(jobId);
        app.setStatus(Application.Status.APPLIED);
        applications.save(app);
        System.out.println("[ApplicationController] Application saved - ID: " + app.getId() + ", User: " + user.getEmail() + ", JobPostId: " + jobId);
        
        // Trigger notification: Notify HR about new application
        JobPost job = jobRepo.findById(jobId).orElse(null);
        if (job != null && job.getEmployerEmail() != null) {
            User hrUser = users.findByEmail(job.getEmployerEmail()).orElse(null);
            if (hrUser != null) {
                String userName = user.getFullName() != null ? user.getFullName() : user.getEmail();
                String role = job.getPostProfile() != null ? job.getPostProfile() : "the position";
                String notificationMessage = userName + " applied for " + role;
                notificationService.createNotificationForHR(
                    hrUser,
                    notificationMessage,
                    "bi-person-plus",
                    "APPLICATION",
                    app.getId()
                );
                System.out.println("[ApplicationController] Notification sent to HR: " + job.getEmployerEmail());
                
                // Send email to HR
                String hrName = hrUser.getFullName() != null ? hrUser.getFullName() : hrUser.getEmail();
                emailService.sendHRApplicationNotificationEmail(hrUser.getEmail(), hrName, userName, role);
            }
        }
        
        // Send email to user confirming application
        String userName = user.getFullName() != null ? user.getFullName() : user.getEmail();
        String jobTitle = job != null && job.getPostProfile() != null ? job.getPostProfile() : "the position";
        String companyName = job != null && job.getEmployerEmail() != null 
            ? job.getEmployerEmail().split("@")[0] 
            : "the company";
        emailService.sendJobApplicationEmail(user.getEmail(), userName, jobTitle, companyName);
        
        ra.addFlashAttribute("message", "Application submitted.");
        return "redirect:/viewalljobs";
    }

    @PostMapping(value = "/jobs/{id}/apply-ajax", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> applyAjax(@PathVariable("id") Integer jobId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return ResponseEntity.status(401).body(java.util.Map.of("status", "error", "message", "Please login."));
        }
        User user = users.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body(java.util.Map.of("status", "error", "message", "User not found."));
        }
        boolean exists = applications.findByUserAndJobPostId(user, jobId).isPresent();
        if (exists) {
            return ResponseEntity.ok(java.util.Map.of("status", "ok", "message", "Already applied.", "applied", true));
        }
        
        // Check if user has any active application (not REJECTED)
        // Active statuses: APPLIED, SHORTLISTED, INTERVIEW, HIRED
        boolean hasActiveApplication = applications.existsByUserAndStatusNot(user, Application.Status.REJECTED);
        if (hasActiveApplication) {
            // Find the active application to show details
            java.util.List<Application> activeApps = applications.findByUserAndStatusNot(user, Application.Status.REJECTED);
            if (!activeApps.isEmpty()) {
                Application activeApp = activeApps.get(0);
                JobPost activeJob = jobRepo.findById(activeApp.getJobPostId()).orElse(null);
                String jobTitle = activeJob != null && activeJob.getPostProfile() != null 
                    ? activeJob.getPostProfile() 
                    : "another job";
                String statusMessage = "You already have an active application for \"" + jobTitle + "\" with status: " + activeApp.getStatus() + ". Please wait for HR to respond or get rejected before applying for another job.";
                return ResponseEntity.ok(java.util.Map.of("status", "error", "message", statusMessage, "applied", false));
            } else {
                return ResponseEntity.ok(java.util.Map.of("status", "error", "message", "You already have an active application. Please wait for HR to respond or get rejected before applying for another job.", "applied", false));
            }
        }
        
        Application app = new Application();
        app.setUser(user);
        app.setJobPostId(jobId);
        app.setStatus(Application.Status.APPLIED);
        applications.save(app);
        System.out.println("[ApplicationController] Application saved (AJAX) - ID: " + app.getId() + ", User: " + user.getEmail() + ", JobPostId: " + jobId);
        
        // Trigger notification: Notify HR about new application
        JobPost job = jobRepo.findById(jobId).orElse(null);
        if (job != null && job.getEmployerEmail() != null) {
            User hrUser = users.findByEmail(job.getEmployerEmail()).orElse(null);
            if (hrUser != null) {
                String userName = user.getFullName() != null ? user.getFullName() : user.getEmail();
                String role = job.getPostProfile() != null ? job.getPostProfile() : "the position";
                String notificationMessage = userName + " applied for " + role;
                notificationService.createNotificationForHR(
                    hrUser,
                    notificationMessage,
                    "bi-person-plus",
                    "APPLICATION",
                    app.getId()
                );
                System.out.println("[ApplicationController] Notification sent to HR (AJAX): " + job.getEmployerEmail());
                
                // Send email to HR
                String hrName = hrUser.getFullName() != null ? hrUser.getFullName() : hrUser.getEmail();
                emailService.sendHRApplicationNotificationEmail(hrUser.getEmail(), hrName, userName, role);
            }
        }
        
        // Send email to user confirming application
        String userName = user.getFullName() != null ? user.getFullName() : user.getEmail();
        String jobTitle = job != null && job.getPostProfile() != null ? job.getPostProfile() : "the position";
        String companyName = job != null && job.getEmployerEmail() != null 
            ? job.getEmployerEmail().split("@")[0] 
            : "the company";
        emailService.sendJobApplicationEmail(user.getEmail(), userName, jobTitle, companyName);
        
        return ResponseEntity.ok(java.util.Map.of("status", "ok", "message", "Application submitted.", "applied", true));
    }
}
