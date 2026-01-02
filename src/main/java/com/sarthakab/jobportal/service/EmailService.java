package com.sarthakab.jobportal.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;

/**
 * Email Service for sending real-time email notifications
 */
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.base.url:http://localhost:8081}")
    private String baseUrl;

    /**
     * Send simple text email
     */
    @Async("taskExecutor")
    public void sendSimpleEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            System.out.println("[EmailService] Simple email sent to: " + to);
        } catch (Exception e) {
            System.err.println("[EmailService] Error sending email to " + to + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Convenience method for sending simple text emails
     * This method is provided for backward compatibility
     */
    public void send(String to, String subject, String text) {
        sendSimpleEmail(to, subject, text);
    }

    /**
     * Send HTML email using Thymeleaf template
     */
    @Async("taskExecutor")
    public void sendHtmlEmail(String to, String subject, String templateName, Context context) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            try {
                helper.setFrom(fromEmail, "NextHire");
            } catch (UnsupportedEncodingException e) {
                helper.setFrom(fromEmail);
            }
            helper.setTo(to);
            helper.setSubject(subject);
            
            String htmlContent = templateEngine.process(templateName, context);
            helper.setText(htmlContent, true);
            
            mailSender.send(mimeMessage);
            System.out.println("[EmailService] HTML email sent to: " + to);
        } catch (MessagingException e) {
            System.err.println("[EmailService] Error sending HTML email to " + to + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Send email when user applies for a job
     */
    public void sendJobApplicationEmail(String userEmail, String userName, String jobTitle, String companyName) {
        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("jobTitle", jobTitle);
        context.setVariable("companyName", companyName);
        context.setVariable("baseUrl", baseUrl);
        
        String subject = "Application Submitted: " + jobTitle;
        sendHtmlEmail(userEmail, subject, "email/job_application", context);
    }

    /**
     * Send email to HR when user applies for their job
     */
    public void sendHRApplicationNotificationEmail(String hrEmail, String hrName, String userName, String jobTitle) {
        Context context = new Context();
        context.setVariable("hrName", hrName != null ? hrName : "HR Manager");
        context.setVariable("userName", userName);
        context.setVariable("jobTitle", jobTitle);
        context.setVariable("baseUrl", baseUrl);
        
        String subject = "New Application: " + userName + " applied for " + jobTitle;
        sendHtmlEmail(hrEmail, subject, "email/hr_application_notification", context);
    }

    /**
     * Send email when HR shortlists a user
     */
    public void sendShortlistedEmail(String userEmail, String userName, String jobTitle, String companyName) {
        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("jobTitle", jobTitle);
        context.setVariable("companyName", companyName);
        context.setVariable("baseUrl", baseUrl);
        
        String subject = "Congratulations! You've been shortlisted for " + jobTitle;
        sendHtmlEmail(userEmail, subject, "email/shortlisted", context);
    }

    /**
     * Send email when HR rejects a user
     */
    public void sendRejectedEmail(String userEmail, String userName, String jobTitle, String companyName) {
        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("jobTitle", jobTitle);
        context.setVariable("companyName", companyName);
        context.setVariable("baseUrl", baseUrl);
        
        String subject = "Update on your application for " + jobTitle;
        sendHtmlEmail(userEmail, subject, "email/rejected", context);
    }

    /**
     * Send email when user clears an exam (score >= 60%)
     */
    public void sendExamClearedEmail(String userEmail, String userName, String examName, int score) {
        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("examName", examName);
        context.setVariable("score", score);
        context.setVariable("baseUrl", baseUrl);
        
        String subject = "Congratulations! You cleared " + examName;
        sendHtmlEmail(userEmail, subject, "email/exam_cleared", context);
    }

    /**
     * Send email when user fails an exam (score < 60%)
     */
    public void sendExamFailedEmail(String userEmail, String userName, String examName, int score) {
        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("examName", examName);
        context.setVariable("score", score);
        context.setVariable("baseUrl", baseUrl);
        
        String subject = "Update on " + examName + " - Keep Practicing!";
        sendHtmlEmail(userEmail, subject, "email/exam_failed", context);
    }

    /**
     * Send email to all users when HR posts a new job
     */
    public void sendNewJobPostedEmail(String userEmail, String userName, String jobTitle, String companyName, String jobDescription) {
        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("jobTitle", jobTitle);
        context.setVariable("companyName", companyName);
        context.setVariable("jobDescription", jobDescription);
        context.setVariable("baseUrl", baseUrl);
        
        String subject = "New Job Opportunity: " + jobTitle + " at " + companyName;
        sendHtmlEmail(userEmail, subject, "email/new_job_posted", context);
    }
}
