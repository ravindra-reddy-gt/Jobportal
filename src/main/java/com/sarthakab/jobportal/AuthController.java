package com.sarthakab.jobportal;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.sarthakab.jobportal.model.Role;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.RoleRepository;
import com.sarthakab.jobportal.repository.UserRepository;

import jakarta.validation.Valid;

/**
 * Authentication Controller (LoginController)
 * 
 * FIXED: Redirect Loop Issues
 * 1. Removed redirect logic from loginPage() - just returns view
 * 2. Spring Security handles authentication redirects naturally
 * 3. Debug logging - tracks all access to login page
 */
@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        System.out.println("[AuthController] Initialized");
    }

    /**
     * Login Page Handler
     * FIXED: No redirects - just returns view
     * Spring Security will handle authentication redirects naturally
     */
    @GetMapping("/login")
    public String loginPage() {
        System.out.println("[AuthController] === Entered Controller: /login ===");
        System.out.println("[AuthController] Returning view: login (no redirects)");
        // CRITICAL FIX: Just return the view - no redirects
        // Spring Security handles authentication redirects naturally
        // If user is authenticated, they won't be able to access this anyway
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        System.out.println("[AuthController] === Entered Controller: /register ===");
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String handleRegister(@Valid @ModelAttribute("user") User form, BindingResult br, Model model) {
        System.out.println("[AuthController] === Registering new user ===");
        
        if (br.hasErrors()) {
            System.out.println("[AuthController] Registration form has errors");
            return "register";
        }
        if (userRepository.existsByEmail(form.getEmail())) {
            System.out.println("[AuthController] Email already exists: " + form.getEmail());
            model.addAttribute("error", "Email already in use");
            return "register";
        }
        form.setPassword(passwordEncoder.encode(form.getPassword()));
        // Default role SEEKER
        Role seeker = roleRepository.findByName("ROLE_SEEKER").orElseGet(() -> roleRepository.save(new Role("ROLE_SEEKER")));
        form.getRoles().add(seeker);
        userRepository.save(form);
        System.out.println("[AuthController] User registered successfully: " + form.getEmail());
        System.out.println("[AuthController] Redirecting to /login");
        return "redirect:/login";
    }
}
