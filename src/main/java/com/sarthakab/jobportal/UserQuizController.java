package com.sarthakab.jobportal;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sarthakab.jobportal.model.Quiz;
import com.sarthakab.jobportal.model.QuizAttempt;
import com.sarthakab.jobportal.model.QuizQuestion;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.QuizAttemptRepository;
import com.sarthakab.jobportal.repository.ApplicationRepository;
import com.sarthakab.jobportal.repository.QuizQuestionRepository;
import com.sarthakab.jobportal.repository.QuizRepository;
import com.sarthakab.jobportal.repository.UserRepository;
import com.sarthakab.jobportal.repository.JobRepo;
import com.sarthakab.jobportal.service.NotificationService;
import com.sarthakab.jobportal.service.EmailService;

@Controller
@RequestMapping("/user/quizzes")
public class UserQuizController {

    private final QuizRepository quizzes;
    private final QuizQuestionRepository questions;
    private final QuizAttemptRepository attempts;
    private final UserRepository users;
    private final ApplicationRepository applications;
    private final JobRepo jobRepo;
    private final NotificationService notificationService;
    private final EmailService emailService;

    public UserQuizController(QuizRepository quizzes, QuizQuestionRepository questions, QuizAttemptRepository attempts, 
                             UserRepository users, ApplicationRepository applications, JobRepo jobRepo,
                             NotificationService notificationService, EmailService emailService) {
        this.quizzes = quizzes;
        this.questions = questions;
        this.attempts = attempts;
        this.users = users;
        this.applications = applications;
        this.jobRepo = jobRepo;
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    @GetMapping
    public String list(@RequestParam(value = "hideAttempted", required = false) String hideAttempted, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }
        User user = users.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        var apps = applications.findByUser(user);
        java.util.Set<Integer> jobIds = new java.util.HashSet<>();
        for (var a : apps) { jobIds.add(a.getJobPostId()); }
        List<Quiz> list = jobIds.isEmpty() ? java.util.List.of() : quizzes.findByJobPostIdIn(jobIds);
        boolean hide = hideAttempted != null && ("1".equals(hideAttempted) || "true".equalsIgnoreCase(hideAttempted));
        if (hide && !list.isEmpty()) {
            list = list.stream()
                .filter(q -> attempts.findFirstByQuizIdAndUserOrderByCreatedAtDesc(q.getId(), user).isEmpty())
                .toList();
        }
        // Build last attempt score/tips map and average scores
        java.util.Map<Long, Integer> lastScores = new java.util.HashMap<>();
        java.util.Map<Long, Integer> avgScores = new java.util.HashMap<>();
        java.util.Map<Long, String> lastTips = new java.util.HashMap<>();
        for (Quiz q : list) {
            // Get last attempt
            var opt = attempts.findFirstByQuizIdAndUserOrderByCreatedAtDesc(q.getId(), user);
            opt.ifPresent(a -> {
                lastScores.put(q.getId(), a.getScore());
                if (a.getTips() != null && !a.getTips().isBlank()) lastTips.put(q.getId(), a.getTips());
            });
            
            // Calculate average score for this quiz
            List<QuizAttempt> allAttempts = attempts.findByQuizId(q.getId()).stream()
                .filter(a -> a.getUser() != null && a.getUser().getId().equals(user.getId()))
                .toList();
            if (!allAttempts.isEmpty()) {
                double avg = allAttempts.stream()
                    .mapToInt(a -> a.getScore() != null ? a.getScore() : 0)
                    .average()
                    .orElse(0.0);
                avgScores.put(q.getId(), (int)Math.round(avg));
            }
        }
        model.addAttribute("quizzes", list);
        model.addAttribute("hideAttempted", hide);
        model.addAttribute("lastScores", lastScores);
        model.addAttribute("avgScores", avgScores);
        model.addAttribute("lastTips", lastTips);
        return "user_quizzes";
    }

    @GetMapping("/{id}")
    public String take(@PathVariable("id") Long id, Model model) {
        Quiz quiz = quizzes.findById(id).orElse(null);
        if (quiz == null) return "redirect:/user/quizzes";
        List<QuizQuestion> qs = questions.findByQuizId(id);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", qs);
        return "user_quiz_take";
    }

    @PostMapping("/{id}")
    public String submit(@PathVariable("id") Long id, @RequestParam java.util.Map<String,String> form, Model model, RedirectAttributes redirectAttributes) {
        Quiz quiz = quizzes.findById(id).orElse(null);
        if (quiz == null) return "redirect:/user/quizzes";
        List<QuizQuestion> qs = questions.findByQuizId(id);
        int total = qs.size();
        int correct = 0;
        for (QuizQuestion q : qs) {
            String chosen = form.get("q_" + q.getId());
            if (chosen != null && chosen.equalsIgnoreCase(q.getCorrectOption())) {
                correct++;
            }
        }
        int score = total == 0 ? 0 : (int)Math.round((correct * 100.0) / total);
        String remark = score >= 80 ? "Excellent" : (score >= 60 ? "Good" : "Needs improvement");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (auth != null) ? users.findByEmail(auth.getName()).orElse(null) : null;
        QuizAttempt saved = null;
        if (user != null) {
            QuizAttempt attempt = new QuizAttempt();
            attempt.setQuizId(id);
            attempt.setUser(user);
            attempt.setScore(score);
            attempt.setRemark(remark);
            saved = attempts.save(attempt);
            
            // AUTOMATIC SHORTLISTING: If score >= 60%, mark user as shortlisted
            boolean wasShortlisted = user.isShortlisted();
            if (score >= 60) {
                user.setShortlisted(true);
                users.save(user);
                System.out.println("[UserQuizController] User " + user.getEmail() + " shortlisted automatically (score: " + score + "%)");
            } else {
                user.setShortlisted(false);
                users.save(user);
                System.out.println("[UserQuizController] User " + user.getEmail() + " not shortlisted (score: " + score + "%)");
            }
            
            // Add flash attribute for toast notification
            if (score >= 60 && !wasShortlisted) {
                redirectAttributes.addFlashAttribute("shortlistedSuccess", true);
            } else if (score < 60) {
                redirectAttributes.addFlashAttribute("notShortlisted", true);
            }
            
            // Trigger notifications for quiz completion
            // User notification
            String userName = user.getFullName() != null ? user.getFullName() : user.getEmail();
            String quizTitle = quiz.getTitle() != null ? quiz.getTitle() : "Quiz";
            
            if (score >= 60) {
                notificationService.createNotificationForUser(
                    user,
                    "Congratulations! You have cleared the test.",
                    "bi-award",
                    "QUIZ",
                    saved.getId()
                );
                // Send email to user (with error handling)
                try {
                    emailService.sendExamClearedEmail(user.getEmail(), userName, quizTitle, score);
                    System.out.println("[UserQuizController] Exam cleared email sent to: " + user.getEmail());
                } catch (Exception e) {
                    System.err.println("[UserQuizController] Error sending exam cleared email: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                notificationService.createNotificationForUser(
                    user,
                    "You have not cleared the test. Please try again.",
                    "bi-award",
                    "QUIZ",
                    saved.getId()
                );
                // Send email to user (with error handling)
                try {
                    emailService.sendExamFailedEmail(user.getEmail(), userName, quizTitle, score);
                    System.out.println("[UserQuizController] Exam failed email sent to: " + user.getEmail());
                } catch (Exception e) {
                    System.err.println("[UserQuizController] Error sending exam failed email: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            // HR notification - notify all HRs about quiz result
            String role = "the position";
            if (quiz.getJobPostId() != null) {
                var jobOpt = jobRepo.findById(quiz.getJobPostId());
                if (jobOpt.isPresent()) {
                    role = jobOpt.get().getPostProfile() != null ? jobOpt.get().getPostProfile() : "the position";
                }
            }
            
            String hrMessage = score >= 60 
                ? userName + " cleared the Quiz for " + role
                : userName + " failed the Quiz for " + role;
            
            notificationService.createNotificationForAllHRs(
                hrMessage,
                "bi-award",
                "QUIZ",
                saved.getId()
            );
            
            System.out.println("[UserQuizController] Notifications sent - User: " + (score >= 60 ? "cleared" : "failed") + ", HRs notified");
        }
        // Add attributes to redirectAttributes for flash scope (will be available after redirect)
        redirectAttributes.addFlashAttribute("quiz", quiz);
        redirectAttributes.addFlashAttribute("score", score);
        redirectAttributes.addFlashAttribute("remark", remark);
        // Calculate average score
        int avgScore = 0;
        if (user != null) {
            List<QuizAttempt> allAttempts = attempts.findByQuizId(id).stream()
                .filter(a -> a.getUser() != null && a.getUser().getId().equals(user.getId()))
                .toList();
            if (!allAttempts.isEmpty()) {
                double avg = allAttempts.stream()
                    .mapToInt(a -> a.getScore() != null ? a.getScore() : 0)
                    .average()
                    .orElse(0.0);
                avgScore = (int)Math.round(avg);
            }
        }
        redirectAttributes.addFlashAttribute("avgScore", avgScore);
        
        if (saved != null && saved.getTips() != null) {
            redirectAttributes.addFlashAttribute("tips", saved.getTips());
        } else {
            // Load latest tips if any (in case HR already added on a previous attempt)
            if (user != null) {
                var latest = attempts.findFirstByQuizIdAndUserOrderByCreatedAtDesc(id, user);
                latest.ifPresent(a -> { 
                    if (a.getTips() != null) {
                        redirectAttributes.addFlashAttribute("tips", a.getTips());
                    }
                });
            }
        }
        
        return "redirect:/user/quizzes/result/" + id;
    }

    @GetMapping("/result/{id}")
    public String result(@PathVariable("id") Long id, Model model) {
        // Data is passed via flash attributes, so retrieve them
        Integer score = (Integer) model.asMap().get("score");
        String remark = (String) model.asMap().get("remark");
        Quiz quiz = (Quiz) model.asMap().get("quiz");
        Integer avgScore = (Integer) model.asMap().get("avgScore");
        String tips = (String) model.asMap().get("tips");
        Boolean shortlistedSuccess = (Boolean) model.asMap().get("shortlistedSuccess");
        Boolean notShortlisted = (Boolean) model.asMap().get("notShortlisted");

        if (score == null || quiz == null) {
            // If direct access or refresh, redirect to quiz list
            return "redirect:/user/quizzes";
        }

        model.addAttribute("score", score);
        model.addAttribute("remark", remark);
        model.addAttribute("quiz", quiz);
        model.addAttribute("avgScore", avgScore != null ? avgScore : 0);
        if (tips != null) {
            model.addAttribute("tips", tips);
        }
        model.addAttribute("shortlistedSuccess", shortlistedSuccess != null && shortlistedSuccess);
        model.addAttribute("notShortlisted", notShortlisted != null && notShortlisted);
        return "user_quiz_result";
    }
}
