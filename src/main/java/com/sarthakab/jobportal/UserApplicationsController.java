package com.sarthakab.jobportal;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.sarthakab.jobportal.model.Application;
import com.sarthakab.jobportal.model.JobPost;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.ApplicationRepository;
import com.sarthakab.jobportal.repository.JobRepo;
import com.sarthakab.jobportal.repository.UserRepository;

@Controller
@RequestMapping("/user")
public class UserApplicationsController {

    private final ApplicationRepository applications;
    private final UserRepository users;
    private final JobRepo jobs;

    public UserApplicationsController(ApplicationRepository applications, UserRepository users, JobRepo jobs) {
        this.applications = applications;
        this.users = users;
        this.jobs = jobs;
    }

    @GetMapping("/applications")
    public String myApplications(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "auth_choose";
        }
        User user = users.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        List<Application> list = applications.findByUser(user);
        Map<Integer, JobPost> jobMap = list.stream()
            .map(Application::getJobPostId)
            .distinct()
            .map(id -> jobs.findById(id).orElse(null))
            .filter(j -> j != null)
            .collect(Collectors.toMap(JobPost::getPostId, j -> j));
        model.addAttribute("applications", list);
        model.addAttribute("jobMap", jobMap);
        return "user_applications";
    }
}
