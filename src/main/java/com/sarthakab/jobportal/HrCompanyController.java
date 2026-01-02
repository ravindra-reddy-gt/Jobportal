package com.sarthakab.jobportal;

import java.util.Comparator;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.sarthakab.jobportal.model.EmployerRequest;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.EmployerRequestRepository;
import com.sarthakab.jobportal.repository.JobRepo;
import com.sarthakab.jobportal.repository.UserRepository;

@Controller
@RequestMapping("/hr")
public class HrCompanyController {

    private final EmployerRequestRepository employerRequests;
    private final UserRepository users;
    private final JobRepo jobRepo;

    public HrCompanyController(EmployerRequestRepository employerRequests, UserRepository users, JobRepo jobRepo) {
        this.employerRequests = employerRequests;
        this.users = users;
        this.jobRepo = jobRepo;
    }

    @GetMapping({"/company", "/company-profile"})
    public String companyProfile(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "auth_choose";
        }
        User user = users.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        var list = employerRequests.findByUser(user);
        EmployerRequest latest = list.stream()
            .sorted(Comparator.comparing(EmployerRequest::getCreatedAt).reversed())
            .findFirst()
            .orElse(null);
        model.addAttribute("req", latest);
        model.addAttribute("user", user);
        
        // Add additional stats for a more realistic profile
        if (latest != null) {
            // Count jobs posted by this HR
            long jobsCount = jobRepo.findByEmployerEmail(user.getEmail()).size();
            model.addAttribute("jobsCount", jobsCount);
        }
        
        return "hr_company_profile";
    }
}
