package com.sarthakab.jobportal;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sarthakab.jobportal.model.*;
import com.sarthakab.jobportal.model.CareerRecommendation.RecommendationType;
import com.sarthakab.jobportal.repository.*;
import com.sarthakab.jobportal.service.AIRecommendationService;

@Controller
@RequestMapping("/career")
public class CareerAnalyticsController {

    private final AIRecommendationService recommendationService;
    private final CareerRecommendationRepository recommendationRepo;
    private final QuizAttemptRepository quizAttemptRepo;
    private final ApplicationRepository applicationRepo;
    private final UserRepository userRepo;

    public CareerAnalyticsController(
            AIRecommendationService recommendationService,
            CareerRecommendationRepository recommendationRepo,
            QuizAttemptRepository quizAttemptRepo,
            ApplicationRepository applicationRepo,
            UserRepository userRepo) {
        this.recommendationService = recommendationService;
        this.recommendationRepo = recommendationRepo;
        this.quizAttemptRepo = quizAttemptRepo;
        this.applicationRepo = applicationRepo;
        this.userRepo = userRepo;
    }

    @GetMapping("/analytics")
    public String analyticsDashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepo.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        // Get active recommendations
        List<CareerRecommendation> recommendations = recommendationRepo.findActiveRecommendations(user, LocalDateTime.now());
        
        // Group by type
        Map<String, List<CareerRecommendation>> byType = recommendations.stream()
            .collect(java.util.stream.Collectors.groupingBy(
                rec -> rec.getType().name(),
                java.util.stream.Collectors.toList()
            ));

        // Get user statistics
        List<QuizAttempt> quizAttempts = quizAttemptRepo.findByUser(user);
        List<Application> applications = applicationRepo.findByUser(user);
        
        double avgQuizScore = quizAttempts.stream()
            .mapToInt(QuizAttempt::getScore)
            .average()
            .orElse(0.0);

        // Count recommendations by type
        long jobRoleCount = byType.getOrDefault("JOB_ROLE", java.util.Collections.emptyList()).size();
        long skillCount = byType.getOrDefault("SKILL", java.util.Collections.emptyList()).size();
        long careerPathCount = byType.getOrDefault("CAREER_PATH", java.util.Collections.emptyList()).size();

        // Unviewed recommendations count
        long unviewedCount = recommendationRepo.countByUserAndViewedFalse(user);

        // Check if user has resume uploaded
        boolean hasResume = user.getResumePath() != null && !user.getResumePath().trim().isEmpty();

        // Add to model
        model.addAttribute("user", user);
        model.addAttribute("recommendations", recommendations);
        model.addAttribute("byType", byType);
        model.addAttribute("jobRoleCount", jobRoleCount);
        model.addAttribute("skillCount", skillCount);
        model.addAttribute("careerPathCount", careerPathCount);
        model.addAttribute("unviewedCount", unviewedCount);
        model.addAttribute("quizAttempts", quizAttempts);
        model.addAttribute("applications", applications);
        model.addAttribute("avgQuizScore", avgQuizScore);
        model.addAttribute("quizCount", quizAttempts.size());
        model.addAttribute("applicationCount", applications.size());
        model.addAttribute("hasResume", hasResume);

        return "career_analytics";
    }

    @PostMapping("/generate")
    public String generateRecommendations(RedirectAttributes ra) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            ra.addFlashAttribute("message", "Please login.");
            return "redirect:/login";
        }

        User user = userRepo.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            ra.addFlashAttribute("message", "User not found.");
            return "redirect:/career/analytics";
        }

        try {
            List<CareerRecommendation> recommendations = recommendationService.generateRecommendations(user);
            ra.addFlashAttribute("message", "Generated " + recommendations.size() + " personalized recommendations!");
        } catch (Exception e) {
            ra.addFlashAttribute("message", "Error generating recommendations: " + e.getMessage());
        }

        return "redirect:/career/analytics";
    }

    @PostMapping("/recommendations/{id}/view")
    public String markAsViewed(@org.springframework.web.bind.annotation.PathVariable("id") Long id, RedirectAttributes ra) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepo.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/career/analytics";
        }

        recommendationRepo.findById(id).ifPresent(rec -> {
            if (rec.getUser().getId().equals(user.getId())) {
                rec.setViewed(true);
                recommendationRepo.save(rec);
            }
        });

        return "redirect:/career/analytics";
    }

    @PostMapping("/recommendations/{id}/delete")
    public String deleteRecommendation(@org.springframework.web.bind.annotation.PathVariable("id") Long id, RedirectAttributes ra) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepo.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/career/analytics";
        }

        recommendationRepo.findById(id).ifPresent(rec -> {
            if (rec.getUser().getId().equals(user.getId())) {
                recommendationRepo.delete(rec);
                ra.addFlashAttribute("message", "Recommendation removed.");
            }
        });

        return "redirect:/career/analytics";
    }
}

