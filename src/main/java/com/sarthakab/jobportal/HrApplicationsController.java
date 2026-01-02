package com.sarthakab.jobportal;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
import com.sarthakab.jobportal.model.JobPost;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.ApplicationRepository;
import com.sarthakab.jobportal.repository.JobRepo;
import com.sarthakab.jobportal.repository.UserRepository;
import com.sarthakab.jobportal.service.EmailService;

@Controller
@RequestMapping("/hr/applications")
public class HrApplicationsController {

    private final ApplicationRepository applications;
    private final JobRepo jobs;
    private final UserRepository users;
    private final EmailService emailService;

    public HrApplicationsController(ApplicationRepository applications, JobRepo jobs,
                                   UserRepository users, EmailService emailService) {
        this.applications = applications;
        this.jobs = jobs;
        this.users = users;
        this.emailService = emailService;
    }

    @GetMapping
    public String list(@RequestParam(value = "status", required = false, defaultValue = "ALL") String status,
                       @RequestParam(value = "scope", required = false, defaultValue = "MY") String scope,
                       Model model) {
        System.out.println("[HrApplicationsController] === Listing applications ===");
        System.out.println("[HrApplicationsController] Status filter: " + status);
        System.out.println("[HrApplicationsController] Scope filter: " + scope);
        
        List<Application> list = applications.findAll();
        System.out.println("[HrApplicationsController] Total applications in DB: " + list.size());
        
        // Scope to jobs owned by logged-in HR (by employerEmail) unless scope=ALL
        if (!"ALL".equalsIgnoreCase(scope)) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth != null ? auth.getName() : null;
            System.out.println("[HrApplicationsController] Logged-in HR email: " + email);
            
            if (email != null) {
                List<JobPost> mine = jobs.findByEmployerEmail(email);
                System.out.println("[HrApplicationsController] Jobs owned by HR: " + (mine != null ? mine.size() : 0));
                
                if (mine != null && !mine.isEmpty()) {
                    Set<Integer> myIds = mine.stream().map(JobPost::getPostId).collect(Collectors.toSet());
                    System.out.println("[HrApplicationsController] HR's job IDs: " + myIds);
                    
                    // Debug: Print all applications and their job IDs
                    System.out.println("[HrApplicationsController] All applications before filtering:");
                    for (Application app : list) {
                        System.out.println("  - Application ID: " + app.getId() + ", JobPostId: " + app.getJobPostId() + ", Status: " + app.getStatus());
                    }
                    
                    list = list.stream().filter(a -> myIds.contains(a.getJobPostId())).collect(Collectors.toList());
                    System.out.println("[HrApplicationsController] Applications after filtering by HR's jobs: " + list.size());
                } else {
                    // No jobs owned: show empty list
                    System.out.println("[HrApplicationsController] HR has no jobs, showing empty list");
                    list = java.util.List.of();
                }
            } else {
                System.out.println("[HrApplicationsController] No authenticated user, showing empty list");
                list = java.util.List.of();
            }
        } else {
            System.out.println("[HrApplicationsController] Scope is ALL, showing all applications");
        }
        
        Application.Status[] allStatuses = Application.Status.values();
        if (!"ALL".equalsIgnoreCase(status)) {
            try {
                Application.Status s = Application.Status.valueOf(status.toUpperCase());
                int beforeFilter = list.size();
                list = list.stream().filter(a -> a.getStatus() == s).collect(Collectors.toList());
                System.out.println("[HrApplicationsController] After status filter (" + s + "): " + list.size() + " (was " + beforeFilter + ")");
            } catch (IllegalArgumentException ignore) { /* keep ALL */ }
        }
        
        // Load job map for quick lookup
        Map<Integer, JobPost> jobMap = list.stream()
            .map(Application::getJobPostId)
            .distinct()
            .map(id -> jobs.findById(id).orElse(null))
            .filter(j -> j != null)
            .collect(Collectors.toMap(JobPost::getPostId, j -> j));

        System.out.println("[HrApplicationsController] Final applications count: " + list.size());
        System.out.println("[HrApplicationsController] Job map size: " + jobMap.size());

        model.addAttribute("applications", list);
        model.addAttribute("jobMap", jobMap);
        model.addAttribute("statuses", Arrays.asList(allStatuses));
        model.addAttribute("activeStatus", status.toUpperCase());
        model.addAttribute("scope", scope.toUpperCase());
        return "hr_applications";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable("id") Long id,
                               @RequestParam("status") String status,
                               RedirectAttributes ra) {
        Application app = applications.findById(id).orElse(null);
        if (app != null) {
            try {
                Application.Status newStatus = Application.Status.valueOf(status.toUpperCase());
                Application.Status oldStatus = app.getStatus();
                app.setStatus(newStatus);
                applications.save(app);
                
                // Send email notification to user based on status change
                User user = app.getUser();
                if (user != null && user.getEmail() != null) {
                    JobPost job = jobs.findById(app.getJobPostId()).orElse(null);
                    if (job != null) {
                        String userName = user.getFullName() != null ? user.getFullName() : user.getEmail();
                        String jobTitle = job.getPostProfile() != null ? job.getPostProfile() : "the position";
                        String companyName = job.getEmployerEmail() != null 
                            ? job.getEmployerEmail().split("@")[0] 
                            : "the company";
                        
                        if (newStatus == Application.Status.SHORTLISTED) {
                            emailService.sendShortlistedEmail(user.getEmail(), userName, jobTitle, companyName);
                            System.out.println("[HrApplicationsController] Shortlisted email sent to: " + user.getEmail());
                        } else if (newStatus == Application.Status.REJECTED) {
                            emailService.sendRejectedEmail(user.getEmail(), userName, jobTitle, companyName);
                            System.out.println("[HrApplicationsController] Rejected email sent to: " + user.getEmail());
                        }
                    }
                }
                
                ra.addFlashAttribute("message", "Application #" + id + " moved to " + newStatus + ".");
            } catch (IllegalArgumentException e) {
                ra.addFlashAttribute("message", "Invalid status.");
            }
        }
        return "redirect:/hr/applications";
    }
}
