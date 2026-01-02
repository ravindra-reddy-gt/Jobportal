package com.sarthakab.jobportal.config;

import java.io.IOException;
import java.util.Collection;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/**
 * Custom Authentication Success Handler
 * 
 * FIXED: Redirect Loop Issues
 * 1. Uses absolute path redirect (without context path to avoid issues)
 * 2. Debug logging to track redirects
 * 3. Proper role-based redirection
 */
public class RoleBasedAuthSuccessHandler implements AuthenticationSuccessHandler {
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {
        
        System.out.println("=== Authentication Success ===");
        System.out.println("Request URI: " + request.getRequestURI());
        System.out.println("Context Path: " + request.getContextPath());
        System.out.println("User: " + authentication.getName());
        
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        String redirectUrl = "/dashboard/user";  // Default for regular users
        
        System.out.println("User roles: ");
        for (GrantedAuthority auth : authorities) {
            String role = auth.getAuthority();
            System.out.println("  - " + role);
            
            if ("ROLE_ADMIN".equals(role)) {
                redirectUrl = "/dashboard/admin";
                break;  // Admin takes highest precedence
            }
            if ("ROLE_EMPLOYER".equals(role)) {
                redirectUrl = "/dashboard/hr";
                // Don't break - ADMIN takes precedence if also present
            }
        }
        
        System.out.println("Redirecting to: " + redirectUrl);
        
        // FIXED: Use absolute path redirect (without context path)
        // This prevents redirect loops caused by context path issues
        response.sendRedirect(redirectUrl);
        
        System.out.println("=== Redirect Complete ===");
    }
}
