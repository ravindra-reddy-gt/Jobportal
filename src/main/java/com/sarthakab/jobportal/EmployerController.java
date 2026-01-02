package com.sarthakab.jobportal;

import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sarthakab.jobportal.model.EmployerRequest;
import com.sarthakab.jobportal.model.Role;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.EmployerRequestRepository;
import com.sarthakab.jobportal.repository.RoleRepository;
import com.sarthakab.jobportal.repository.UserRepository;
import com.sarthakab.jobportal.service.EmailService;

@Controller
@RequestMapping
public class EmployerController {

    private final EmployerRequestRepository employerRequests;
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final EmailService emailService;
    @Value("${app.upload.dir:uploads}")
    private String uploadDir;
    @Value("${app.admin.email}")
    private String adminEmail;

    public EmployerController(EmployerRequestRepository employerRequests, UserRepository users, RoleRepository roles, PasswordEncoder encoder, EmailService emailService) {
        this.employerRequests = employerRequests;
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
        this.emailService = emailService;
    }

    // Show employer registration request form (requires login)
    @GetMapping("/employer/request-registration")
    public String employerRequestForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "auth_choose";
        }
        model.addAttribute("request", new EmployerRequest());
        return "employer_request";
    }

    // Submit employer registration request
    @PostMapping("/employer/request-registration")
    public String submitEmployerRequest(EmployerRequest request,
                                        @RequestParam(value = "idCard", required = false) MultipartFile idCard,
                                        Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "auth_choose";
        }
        User user = users.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        request.setUser(user);
        request.setStatus(EmployerRequest.Status.PENDING);

        // Handle optional ID card upload
        if (idCard != null && !idCard.isEmpty()) {
            try {
                Path dir = Paths.get(uploadDir);
                if (!Files.exists(dir)) {
                    Files.createDirectories(dir);
                }
                String cleanOriginal = idCard.getOriginalFilename() == null ? "idcard" : Path.of(idCard.getOriginalFilename()).getFileName().toString();
                String ext = "";
                int dot = cleanOriginal.lastIndexOf('.');
                if (dot >= 0) ext = cleanOriginal.substring(dot);
                String stored = UUID.randomUUID().toString().replace("-", "") + ext;
                Path target = dir.resolve(stored);
                Files.copy(idCard.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
                request.setIdCardPath(stored); // store only filename
                request.setIdCardOriginalName(cleanOriginal);
                request.setIdCardContentType(idCard.getContentType());
            } catch (IOException e) {
                model.addAttribute("message", "Your request was submitted, but we could not store the ID card. Admin may contact you.");
            }
        }
        employerRequests.save(request);
        model.addAttribute("message", "Your employer verification request has been submitted and is pending review.");
        // Notify admin via email
        if (adminEmail != null && !adminEmail.isBlank()) {
            String subject = "New Employer Access Request";
            String body = "User: " + user.getEmail() + "\nCompany: " + request.getCompanyName() + "\nWebsite: " + (request.getWebsite() == null ? "" : request.getWebsite()) + "\nCompany Email: " + (request.getCompanyEmail() == null ? "" : request.getCompanyEmail()) + "\nCompany/Employee ID: " + (request.getCompanyId() == null ? "" : request.getCompanyId());
            emailService.send(adminEmail, subject, body);
        }
        return "employer_request_submitted";
    }

    // Admin: list pending employer requests
    @GetMapping("/admin/employers/requests")
    public String listEmployerRequests(Model model) {
        List<EmployerRequest> all = employerRequests.findAll();
        model.addAttribute("requests", all);
        return "admin_employer_requests";
    }

    // Admin: approve request -> grant ROLE_EMPLOYER to the user
    @PostMapping("/admin/employers/requests/{id}/approve")
    public String approveEmployer(@PathVariable Long id, RedirectAttributes ra) {
        EmployerRequest req = employerRequests.findById(id).orElse(null);
        if (req != null) {
            req.setStatus(EmployerRequest.Status.APPROVED);
            employerRequests.save(req);
            Role employer = roles.findByName("ROLE_EMPLOYER").orElseGet(() -> roles.save(new Role("ROLE_EMPLOYER")));
            User u = req.getUser();
            if (u != null) {
                u.getRoles().add(employer);
                users.save(u);
            }
            ra.addFlashAttribute("message", "Request #" + id + " approved and HR access granted.");
        }
        return "redirect:/admin/employers/requests";
    }

    // Admin: reject request
    @PostMapping("/admin/employers/requests/{id}/reject")
    public String rejectEmployer(@PathVariable Long id, RedirectAttributes ra) {
        EmployerRequest req = employerRequests.findById(id).orElse(null);
        if (req != null) {
            req.setStatus(EmployerRequest.Status.REJECTED);
            employerRequests.save(req);
            ra.addFlashAttribute("message", "Request #" + id + " rejected.");
        }
        return "redirect:/admin/employers/requests";
    }
}
