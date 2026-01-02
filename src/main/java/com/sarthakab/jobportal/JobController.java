package com.sarthakab.jobportal;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.sarthakab.jobportal.model.JobPost;
import com.sarthakab.jobportal.model.Application;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.ApplicationRepository;
import com.sarthakab.jobportal.repository.UserRepository;
import com.sarthakab.jobportal.service.JobService;
import com.sarthakab.jobportal.service.NotificationService;
import com.sarthakab.jobportal.service.EmailService;

/**
 * Job Controller - Handles Home and Job-related pages
 * 
 * FIXED: Redirect Loop Issues
 * 1. Debug logging - tracks all access to /home and /
 * 2. No redirects in /home or / - just returns views
 * 3. Public pages work correctly
 */
@Controller
public class JobController {
    @Autowired
    private JobService service;
    private final ApplicationRepository applications;
    private final UserRepository users;
    private final NotificationService notificationService;
    private final EmailService emailService;

    public JobController(ApplicationRepository applications, UserRepository users, 
                        NotificationService notificationService, EmailService emailService) {
        this.applications = applications;
        this.users = users;
        this.notificationService = notificationService;
        this.emailService = emailService;
        System.out.println("[JobController] Initialized");
    }
	
	/**
	 * Root URL Handler
	 * FIXED: No redirects - just returns loading page
	 */
	@GetMapping("/")
	public String root() {
		System.out.println("[JobController] === Entered Controller: / ===");
		System.out.println("[JobController] Returning view: loading");
		return "loading";  // Returns loading.jsp or loading.html
	}
	
	/**
	 * Home Page Handler
	 * FIXED: No redirects - just returns home page
	 * This is a public page, so no authentication check needed
	 */
	@GetMapping("/home")
	public String home() {
		System.out.println("[JobController] === Entered Controller: /home ===");
		System.out.println("[JobController] Returning view: home");
		return "home";  // Returns home.jsp or home.html
	}
	
	/**
	 * Features Page Handler
	 * Shows platform features and capabilities
	 */
	@GetMapping("/features")
	public String features(Model model) {
		System.out.println("[JobController] === Entered Controller: /features ===");
		
		// Add some stats for the features page
		long totalJobs = service.getAllJobs().size();
		long totalUsers = users.count();
		long totalEmployers = users.countByRoles_Name("ROLE_EMPLOYER");
		
		model.addAttribute("totalJobs", totalJobs);
		model.addAttribute("totalUsers", totalUsers);
		model.addAttribute("totalCompanies", totalEmployers);
		
		System.out.println("[JobController] Returning view: features");
		return "features";
	}
	
	@GetMapping("/addjob")
	public String addJob() {
		System.out.println("[JobController] === Entered Controller: /addjob ===");
		return "addjob";
	}
	
	@PostMapping("handleForm")
	public String jobAddSuccess(JobPost jobPost, RedirectAttributes ra) {
		System.out.println("[JobController] === Handling job form submission ===");
		
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String employerEmail = null;
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            employerEmail = auth.getName();
            jobPost.setEmployerEmail(employerEmail);
            System.out.println("[JobController] Setting employerEmail to: " + employerEmail);
        } else {
            System.out.println("[JobController] WARNING: No authenticated user, employerEmail will be null!");
        }
        jobPost.setPostId(null);
        JobPost savedJob = service.addJob(jobPost);
        System.out.println("[JobController] Job saved with ID: " + savedJob.getPostId() + ", employerEmail: " + savedJob.getEmployerEmail());
        
        // Trigger notification: Notify all users about new job posting
        String companyName = savedJob.getEmployerEmail() != null ? savedJob.getEmployerEmail().split("@")[0] : "Company";
        String notificationMessage = "New job posted by " + companyName + " for " + savedJob.getPostProfile();
        notificationService.createNotificationForAllUsers(
            notificationMessage,
            "bi-briefcase",
            "JOB",
            savedJob.getPostId().longValue()
        );
        System.out.println("[JobController] Notification sent to all users about new job: " + savedJob.getPostProfile());
        
        // Send email to all users about new job posting
        String jobTitle = savedJob.getPostProfile() != null ? savedJob.getPostProfile() : "New Position";
        String jobDescription = savedJob.getPostDesc() != null ? savedJob.getPostDesc() : "Check out this new opportunity!";
        List<User> allUsers = users.findAll();
        for (User user : allUsers) {
            if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                String userName = user.getFullName() != null ? user.getFullName() : user.getEmail();
                emailService.sendNewJobPostedEmail(user.getEmail(), userName, jobTitle, companyName, jobDescription);
            }
        }
        System.out.println("[JobController] New job email sent to " + allUsers.size() + " users");
        
        ra.addFlashAttribute("message", "Job created successfully.");
        
        System.out.println("[JobController] Redirecting to /dashboard/hr");
        return "redirect:/dashboard/hr";
	}
	
	@GetMapping("viewalljobs")
	public String viewAllJobs(
			@RequestParam(value = "search", required = false) String search,
			@RequestParam(value = "profile", required = false) String profile,
			@RequestParam(value = "location", required = false) String location,
			Model m) {
		System.out.println("[JobController] === Entered Controller: /viewalljobs ===");
		
        List<JobPost> jobs;
        
        if (profile != null || location != null) {
            jobs = service.searchJobsByProfileAndLocation(profile, location);
        } 
        else if (search != null && !search.trim().isEmpty()) {
            jobs = service.searchJobs(search);
        } 
        else {
            jobs = service.getAllJobs();
        }
        
        m.addAttribute("jobPosts", jobs);
        m.addAttribute("searchQuery", search != null ? search : "");
        m.addAttribute("profileQuery", profile != null ? profile : "");
        m.addAttribute("locationQuery", location != null ? location : "");
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            User u = users.findByEmail(auth.getName()).orElse(null);
            if (u != null) {
                Set<Integer> applied = applications.findByUser(u).stream()
                    .map(Application::getJobPostId)
                    .collect(Collectors.toSet());
                m.addAttribute("appliedJobIds", applied);
                
                // Check if user has any active application (not REJECTED)
                boolean hasActiveApplication = applications.existsByUserAndStatusNot(u, Application.Status.REJECTED);
                m.addAttribute("hasActiveApplication", hasActiveApplication);
                
                // Get active application details for display
                if (hasActiveApplication) {
                    List<Application> activeApps = applications.findByUserAndStatusNot(u, Application.Status.REJECTED);
                    if (!activeApps.isEmpty()) {
                        Application activeApp = activeApps.get(0);
                        JobPost activeJob = service.getJobPostDetails(activeApp.getJobPostId());
                        m.addAttribute("activeApplication", activeApp);
                        m.addAttribute("activeJobTitle", activeJob != null && activeJob.getPostProfile() != null 
                            ? activeJob.getPostProfile() 
                            : "another job");
                    }
                }
            }
        }
        
        System.out.println("[JobController] Returning view: viewalljobs");
        return "viewalljobs";
    }
	
	@GetMapping("/updateJobPost")
	public String showUpdateJobPage(@RequestParam("postId") Integer postId, Model model) {
		System.out.println("[JobController] === Entered Controller: /updateJobPost ===");
		System.out.println("[JobController] Post ID: " + postId);
		
	    JobPost jobPost = service.getJobPostDetails(postId);
	    model.addAttribute("postId", postId);
	    model.addAttribute("jobPost", jobPost);
	    
	    return "updateJobPost";
	}
	
	@PostMapping("/updateJob")
    public String updateJobPost(@ModelAttribute JobPost jobPost) {
		System.out.println("[JobController] === Updating job post ===");
        service.updateJobPost(jobPost);
        
        System.out.println("[JobController] Redirecting to /viewalljobs");
        return "redirect:/viewalljobs";
    }
    
    @DeleteMapping("/deleteJobPost/{postId}")
    public String deleteJobPost(@PathVariable int postId) {
    	System.out.println("[JobController] === Deleting job post ===");
    	System.out.println("[JobController] Post ID: " + postId);
    	
        service.deleteJobPost(postId);
        
        System.out.println("[JobController] Redirecting to /viewalljobs");
        return "redirect:/viewalljobs";
    }
    
    /**
     * View Single Job Details
     * Handles /jobs/{id} route to display individual job details
     */
    @GetMapping("/jobs/{id}")
    public String viewJobDetails(@PathVariable("id") Integer jobId, Model model) {
        System.out.println("[JobController] === Entered Controller: /jobs/" + jobId + " ===");
        
        JobPost jobPost = service.getJobPostDetails(jobId);
        if (jobPost == null) {
            System.out.println("[JobController] Job not found with ID: " + jobId);
            return "redirect:/viewalljobs?error=Job not found";
        }
        
        model.addAttribute("jobPost", jobPost);
        
        // Check if user has applied to this job and active application status
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            User u = users.findByEmail(auth.getName()).orElse(null);
            if (u != null) {
                boolean hasApplied = applications.findByUser(u).stream()
                    .anyMatch(app -> app.getJobPostId().equals(jobId));
                model.addAttribute("hasApplied", hasApplied);
                
                // Check if user has any active application (not REJECTED) for other jobs
                boolean hasActiveApplication = applications.existsByUserAndStatusNot(u, Application.Status.REJECTED);
                model.addAttribute("hasActiveApplication", hasActiveApplication);
                
                // Get active application details for display
                if (hasActiveApplication) {
                    List<Application> activeApps = applications.findByUserAndStatusNot(u, Application.Status.REJECTED);
                    if (!activeApps.isEmpty()) {
                        Application activeApp = activeApps.get(0);
                        // Only show active application info if it's for a different job
                        if (!activeApp.getJobPostId().equals(jobId)) {
                            JobPost activeJob = service.getJobPostDetails(activeApp.getJobPostId());
                            model.addAttribute("activeApplication", activeApp);
                            model.addAttribute("activeJobTitle", activeJob != null && activeJob.getPostProfile() != null 
                                ? activeJob.getPostProfile() 
                                : "another job");
                        }
                    }
                }
            }
        }
        
        System.out.println("[JobController] Returning view: job_details");
        return "job_details";
    }
}
