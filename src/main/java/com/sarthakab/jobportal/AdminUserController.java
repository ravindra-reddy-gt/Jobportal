package com.sarthakab.jobportal;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.sarthakab.jobportal.model.EmployerRequest;
import com.sarthakab.jobportal.model.Role;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.EmployerRequestRepository;
import com.sarthakab.jobportal.repository.RoleRepository;
import com.sarthakab.jobportal.repository.UserRepository;

@Controller
@RequestMapping("/admin")
public class AdminUserController {

    private final UserRepository users;
    private final RoleRepository roles;
    private final EmployerRequestRepository employerRequests;
    private final PasswordEncoder encoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    public AdminUserController(UserRepository users, RoleRepository roles, EmployerRequestRepository employerRequests, PasswordEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.employerRequests = employerRequests;
        this.encoder = encoder;
    }

    @GetMapping("/users")
    public String listUsers(@RequestParam(value = "filter", required = false) String filter, Model model) {
        List<User> all = users.findAll();
        if ("hr".equalsIgnoreCase(filter)) {
            all = all.stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> "ROLE_EMPLOYER".equals(r.getName())))
                .toList();
        } else if ("user".equalsIgnoreCase(filter)) {
            all = all.stream()
                .filter(u -> u.getRoles().stream().noneMatch(r -> "ROLE_EMPLOYER".equals(r.getName())))
                .toList();
        }
        model.addAttribute("users", all);
        model.addAttribute("filter", filter == null ? "all" : filter.toLowerCase());
        model.addAttribute("EMPLOYER_ROLE", "ROLE_EMPLOYER");
        model.addAttribute("ADMIN_EMAIL", adminEmail);
        return "admin_users";
    }

    @PostMapping("/users/{id}/revoke-hr")
    public String revokeHr(@PathVariable Long id, RedirectAttributes ra) {
        User u = users.findById(id).orElse(null);
        if (u != null) {
            Role employer = roles.findByName("ROLE_EMPLOYER").orElse(null);
            if (employer != null && u.getRoles().removeIf(r -> "ROLE_EMPLOYER".equals(r.getName()))) {
                users.save(u);
                ra.addFlashAttribute("message", "HR role revoked for user #" + id + ".");
            } else {
                ra.addFlashAttribute("message", "User #" + id + " does not have HR role.");
            }
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes ra) {
        User u = users.findById(id).orElse(null);
        if (u != null) {
            if (adminEmail != null && adminEmail.equalsIgnoreCase(u.getEmail())) {
                ra.addFlashAttribute("message", "Cannot delete the fixed admin account.");
                return "redirect:/admin/users";
            }
            List<EmployerRequest> reqs = employerRequests.findByUser(u);
            if (!reqs.isEmpty()) {
                employerRequests.deleteAll(reqs);
            }
            users.delete(u);
            ra.addFlashAttribute("message", "User #" + id + " deleted.");
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/reset-password")
    public String resetPassword(@PathVariable Long id, RedirectAttributes ra) {
        User u = users.findById(id).orElse(null);
        if (u != null) {
            // Generate a temporary password
            String temp = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 10);
            u.setPassword(encoder.encode(temp));
            users.save(u);
            ra.addFlashAttribute("message", "Temporary password for user #" + id + ": " + temp);
        }
        return "redirect:/admin/users";
    }
}
