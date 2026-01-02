package com.sarthakab.jobportal.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.sarthakab.jobportal.model.Role;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.RoleRepository;
import com.sarthakab.jobportal.repository.UserRepository;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    public AdminSeeder(UserRepository users, RoleRepository roles, PasswordEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Ensure ADMIN role exists
        Role adminRole = roles.findByName("ROLE_ADMIN").orElseGet(() -> roles.save(new Role("ROLE_ADMIN")));
        roles.findByName("ROLE_SEEKER").orElseGet(() -> roles.save(new Role("ROLE_SEEKER")));
        roles.findByName("ROLE_EMPLOYER").orElseGet(() -> roles.save(new Role("ROLE_EMPLOYER")));

        // Create fixed admin if missing
        if (!users.existsByEmail(adminEmail)) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setFullName("Administrator");
            admin.setPassword(encoder.encode(adminPassword));
            admin.getRoles().add(adminRole);
            users.save(admin);
            System.out.println("[AdminSeeder] Created fixed admin: " + adminEmail);
        } else {
            // Ensure user has ADMIN role
            users.findByEmail(adminEmail).ifPresent(u -> {
                if (u.getRoles().stream().noneMatch(r -> "ROLE_ADMIN".equals(r.getName()))) {
                    u.getRoles().add(adminRole);
                    users.save(u);
                    System.out.println("[AdminSeeder] Ensured ADMIN role for: " + adminEmail);
                }
            });
        }
    }
}
