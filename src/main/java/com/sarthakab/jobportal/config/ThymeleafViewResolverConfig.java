package com.sarthakab.jobportal.config;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.View;
import org.springframework.web.servlet.ViewResolver;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;

import java.util.Locale;
import java.util.Set;

/**
 * Thymeleaf View Resolver Configuration
 * 
 * Creates a wrapper ViewResolver that checks for JSP-only views first,
 * then delegates to Thymeleaf. This prevents Thymeleaf from throwing
 * exceptions for JSP views like resume_form.jsp.
 */
@Configuration
public class ThymeleafViewResolverConfig implements ApplicationContextAware {

    private ApplicationContext applicationContext;
    
           // JSP-only view names that should be handled by JSP resolver
           private static final Set<String> JSP_ONLY_VIEWS = Set.of(
               "resume_form", "resume_success",
               "interview_start", "interview_coding_start", "interview_question", "interview_code", "interview_feedback", "interview_history"
           );

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    /**
     * Wrapper ViewResolver that checks for JSP-only views first,
     * then delegates to ThymeleafViewResolver.
     * This prevents Thymeleaf from throwing exceptions for JSP views.
     */
    @Bean
    @Primary
    public ViewResolver thymeleafViewResolverWrapper() {
        return new ViewResolver() {
            @Override
            public View resolveViewName(String viewName, Locale locale) throws Exception {
                // If this is a JSP-only view, return null immediately
                // This allows JSP resolver to handle it
                if (JSP_ONLY_VIEWS.contains(viewName)) {
                    System.out.println("[ThymeleafViewResolver] Skipping JSP-only view: " + viewName + " - delegating to JSP resolver");
                    return null; // Return null so JSP resolver can handle it
                }
                
                // Otherwise, delegate to ThymeleafViewResolver
                try {
                    ThymeleafViewResolver thymeleafViewResolver = applicationContext.getBean(ThymeleafViewResolver.class);
                    // Check if Thymeleaf can resolve this view
                    View view = thymeleafViewResolver.resolveViewName(viewName, locale);
                    if (view != null) {
                        return view;
                    }
                    // If Thymeleaf returns null, let JSP resolver try
                    return null;
                } catch (BeansException e) {
                    // If ThymeleafViewResolver is not available, return null
                    System.out.println("[ThymeleafViewResolver] ThymeleafViewResolver not available: " + e.getMessage());
                    return null;
                } catch (org.thymeleaf.exceptions.TemplateInputException e) {
                    // If Thymeleaf can't find the template, return null to let JSP resolver try
                    System.out.println("[ThymeleafViewResolver] Thymeleaf can't resolve view '" + viewName + "': " + e.getMessage() + " - delegating to JSP resolver");
                    return null;
                } catch (Exception e) {
                    // If Thymeleaf throws any other exception, catch it and return null
                    // This allows JSP view resolver to handle the view
                    System.out.println("[ThymeleafViewResolver] Thymeleaf exception for view '" + viewName + "': " + e.getMessage() + " - delegating to JSP resolver");
                    return null;
                }
            }
        };
    }
    
    /**
     * Configure the auto-configured ThymeleafViewResolver to exclude JSP views
     * This is a backup to ensure Thymeleaf doesn't try to resolve JSP views even if called directly
     */
    @org.springframework.context.annotation.Bean
    public static org.springframework.beans.factory.config.BeanPostProcessor thymeleafViewResolverPostProcessor() {
        return new org.springframework.beans.factory.config.BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
                // Configure ALL ThymeleafViewResolver instances (except our wrapper)
                if (bean instanceof ThymeleafViewResolver) {
                    ThymeleafViewResolver resolver = (ThymeleafViewResolver) bean;
                           // Exclude JSP-only view names so Thymeleaf doesn't try to resolve them
                           resolver.setExcludedViewNames(new String[]{
                               "resume_form", "resume_success",
                               "interview_start", "interview_coding_start", "interview_question", "interview_code", "interview_feedback", "interview_history"
                           });
                           System.out.println("[ThymeleafViewResolver] Configured Thymeleaf (bean: " + beanName + ") to exclude JSP view names: resume_form, resume_success, interview_*");
                }
                return bean;
            }
        };
    }
}

