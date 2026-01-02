package com.sarthakab.jobportal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.NullRequestCache;

import com.sarthakab.jobportal.service.CustomUserDetailsService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Spring Security Configuration - FIXED for Redirect Loop
 * 
 * FIXES APPLIED:
 * 1. NullRequestCache - Prevents saved request redirects (main cause of loop)
 * 2. Proper permitAll() order - Public pages BEFORE authenticated rules
 * 3. Correct logout configuration - logoutSuccessUrl("/login?logout")
 * 4. Custom AuthenticationSuccessHandler - Redirects to /dashboard based on role
 * 5. Explicit exception handling - Prevents redirect loops when already on /login
 * 6. Permits /views/** - Allows JSP view resolution without redirect loops
 * 7. Debug logging - Tracks configuration and redirects
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
        System.out.println("[SecurityConfig] Initialized");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new RoleBasedAuthSuccessHandler();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        System.out.println("[SecurityConfig] Configuring SecurityFilterChain...");
        
        http
            .csrf(csrf -> csrf.disable())
            .authenticationProvider(authenticationProvider())
            // Allow WebSocket connections - disable CSRF for WebSocket endpoints
            .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()))
            // CRITICAL FIX: Disable request cache to prevent redirect loops
            // Spring Security saves the original request when redirecting to /login
            // After login, it tries to redirect back, causing a loop
            // NullRequestCache disables this behavior completely
            .requestCache(cache -> cache.requestCache(new NullRequestCache()))
            .authorizeHttpRequests(auth -> auth
                // Static resources - permit all FIRST (order matters!)
                .requestMatchers("/css/**", "/images/**", "/js/**", "/files/**").permitAll()
                // CRITICAL FIX: Permit root-level CSS files
                .requestMatchers("/style.css", "/style1.css", "/favicon.ico").permitAll()
                // CRITICAL FIX: Permit /views/** to allow JSP view resolution
                // When controller returns "login", Spring resolves it to /views/login.jsp
                // Without this, Spring Security treats /views/login.jsp as protected
                .requestMatchers("/views/**").permitAll()
                // CRITICAL FIX: Permit /error to allow Spring Boot error page
                // When an error occurs, Spring Boot redirects to /error
                // Without this, Spring Security treats /error as protected, causing a loop
                .requestMatchers("/error", "/error/**").permitAll()
                // Public pages - permit all BEFORE authenticated rules
                // These must be permitted BEFORE any authenticated() rules
                .requestMatchers("/", "/home", "/login", "/register", "/viewalljobs", "/doLogin", "/loading", "/features").permitAll()
                .requestMatchers("/employer/request-registration").permitAll()
                // Dashboard pages - require authentication
                .requestMatchers("/dashboard/**").authenticated()
                // Admin pages
                .requestMatchers("/dashboard/admin", "/admin/**").hasRole("ADMIN")
                // HR/Employer pages
                .requestMatchers("/addjob", "/handleForm", "/updateJob", "/updateJobPost", "/deleteJobPost/**", "/hr/**").hasRole("EMPLOYER")
                // Authenticated pages - job application requires authentication (MUST come before /jobs/*)
                .requestMatchers("/jobs/*/apply", "/jobs/*/apply-ajax").authenticated()
                // Job viewing - public access to view job details (after apply routes are secured)
                .requestMatchers("/jobs").permitAll()
                .requestMatchers("/jobs/*").permitAll()  // Matches /jobs/{id} for viewing job details
                .requestMatchers("/user/quizzes/**", "/career/**", "/resume/**", "/interview/**").authenticated()
                // Chat endpoints - require authentication
                .requestMatchers("/chat/**").authenticated()
                // WebSocket endpoint - allow for authenticated users (handled by WebSocket security)
                .requestMatchers("/ws/**").permitAll()
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")  // Login page URL - must be permitted
                .loginProcessingUrl("/doLogin")  // Login processing URL (different from login page)
                .usernameParameter("username")
                .passwordParameter("password")
                // FIXED: Using custom success handler instead of defaultSuccessUrl
                // This prevents redirect loops by controlling where users go after login
                .successHandler(authenticationSuccessHandler())  // Redirects to /dashboard based on role
                .failureUrl("/login?error=true")
                .permitAll()  // Allow access to login page and processing URL
            )
            // CRITICAL FIX: Explicit exception handling to prevent redirect loops
            // When already on /login or /views/login.jsp, don't redirect again - just allow the request
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, authException) -> {
                    String requestURI = request.getRequestURI();
                    System.out.println("[SecurityConfig] Exception handling - Request URI: " + requestURI);
                    
                    // CRITICAL: If already on /login, /views/login.jsp, /error, or other public pages, don't redirect
                    // Just allow the request to proceed
                    if (requestURI.equals("/login") || 
                        requestURI.startsWith("/login?") ||
                        requestURI.equals("/views/login.jsp") ||
                        requestURI.startsWith("/views/") ||
                        requestURI.equals("/error") ||
                        requestURI.startsWith("/error/") ||
                        requestURI.equals("/") ||
                        requestURI.equals("/home") ||
                        requestURI.equals("/register") ||
                        requestURI.equals("/viewalljobs") ||
                        requestURI.equals("/loading") ||
                        requestURI.startsWith("/css/") ||
                        requestURI.startsWith("/images/") ||
                        requestURI.startsWith("/js/") ||
                        requestURI.startsWith("/files/")) {
                        System.out.println("[SecurityConfig] Already on public page, allowing request");
                        // Don't redirect - just allow the request
                        try {
                            request.getRequestDispatcher(requestURI).forward(request, response);
                        } catch (Exception e) {
                            System.out.println("[SecurityConfig] Error forwarding request: " + e.getMessage());
                            response.setStatus(HttpServletResponse.SC_OK);
                        }
                    } else {
                        // For protected pages, redirect to login
                        System.out.println("[SecurityConfig] Redirecting protected page to /login");
                        try {
                            response.sendRedirect("/login");
                        } catch (IOException e) {
                            System.out.println("[SecurityConfig] Error redirecting: " + e.getMessage());
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        }
                    }
                })
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                // FIXED: Logout success URL as requested
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)  // Clear session - prevents redirect loops
                .clearAuthentication(true)  // Clear authentication - prevents redirect loops
                .deleteCookies("JSESSIONID")  // Delete session cookie - prevents redirect loops
            );
        
        System.out.println("[SecurityConfig] SecurityFilterChain configured successfully");
        return http.build();
    }
}
