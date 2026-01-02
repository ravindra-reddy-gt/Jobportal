package com.sarthakab.jobportal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

/**
 * Configuration for JSP view resolver
 * This allows Spring Boot to resolve JSP views alongside Thymeleaf
 * 
 * FIXED: View resolver order to allow JSP views to be resolved when Thymeleaf can't find them
 */
@Configuration
public class JspViewResolverConfig {

    @Bean
    public ViewResolver jspViewResolver() {
        InternalResourceViewResolver resolver = new InternalResourceViewResolver();
        // JSP files are in src/main/webapp/views/
        resolver.setPrefix("/views/");
        resolver.setSuffix(".jsp");
        resolver.setViewClass(org.springframework.web.servlet.view.JstlView.class);
        // CRITICAL FIX: Set order to LOWEST_PRECEDENCE (Integer.MAX_VALUE)
        // This ensures Thymeleaf (order 0) is checked FIRST
        // Lower order number = higher priority
        // Order 0 = Thymeleaf (highest priority)
        // Order Integer.MAX_VALUE = JSP (lowest priority - checked last)
        resolver.setOrder(Ordered.LOWEST_PRECEDENCE); // Check JSP after Thymeleaf
        return resolver;
    }
}

