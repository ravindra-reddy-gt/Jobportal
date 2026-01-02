package com.sarthakab.jobportal;

import com.sarthakab.jobportal.model.*;
import com.sarthakab.jobportal.repository.*;
import com.sarthakab.jobportal.service.QuizGeneratorService;
import com.sarthakab.jobportal.service.ResumeParserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller for user practice quizzes
 * Separate from HR quizzes - only for user self-practice
 */
@Controller
@RequestMapping("/practice")
public class PracticeQuizController {

    @Autowired
    private PracticeQuizRepository practiceQuizRepository;

    @Autowired
    private PracticeQuestionRepository practiceQuestionRepository;

    @Autowired
    private PracticeAttemptRepository practiceAttemptRepository;

    @Autowired
    private PracticeAnswerRepository practiceAnswerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private QuizGeneratorService quizGeneratorService;

    @Autowired
    private ResumeParserService resumeParserService;

    /**
     * Show practice quiz start page
     */
    @GetMapping("/start")
    public String showPracticeStart(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        // Check if user has a resume to extract skills
        Optional<Resume> resumeOpt = resumeRepository.findByUser(user);
        List<String> extractedSkills = new ArrayList<>();
        String skillsMessage = "";

        if (resumeOpt.isPresent()) {
            Resume resume = resumeOpt.get();
            extractedSkills = resumeParserService.extractSkills(resume);
            if (!extractedSkills.isEmpty()) {
                skillsMessage = "Based on your resume, we'll generate questions on: " + 
                    String.join(", ", extractedSkills.subList(0, Math.min(5, extractedSkills.size()))) + 
                    (extractedSkills.size() > 5 ? " and more..." : "");
            }
        }

        if (extractedSkills.isEmpty()) {
            skillsMessage = "No skills detected in your resume. We'll generate general questions covering Frontend, Backend, Database, and Core CS topics.";
        }

        model.addAttribute("hasResume", resumeOpt.isPresent());
        model.addAttribute("extractedSkills", extractedSkills);
        model.addAttribute("skillsMessage", skillsMessage);
        model.addAttribute("totalAttempts", practiceAttemptRepository.countByUser(user));

        return "practice_start";
    }

    /**
     * Start a new practice quiz - generates 10 random questions
     */
    @PostMapping("/start")
    public String startPracticeQuiz(RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "User not found.");
            return "redirect:/login";
        }

        // Extract skills from resume
        Optional<Resume> resumeOpt = resumeRepository.findByUser(user);
        List<String> extractedSkills = new ArrayList<>();
        
        if (resumeOpt.isPresent()) {
            extractedSkills = resumeParserService.extractSkills(resumeOpt.get());
        }

        // Create new practice quiz
        PracticeQuiz practiceQuiz = new PracticeQuiz();
        practiceQuiz.setUser(user);
        practiceQuiz.setTitle("AI Practice Quiz - " + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        practiceQuiz.setExtractedSkills(String.join(", ", extractedSkills));
        practiceQuiz.setTotalQuestions(10);
        
        // Generate questions
        List<PracticeQuestion> questions = quizGeneratorService.generateQuestions(practiceQuiz, extractedSkills);
        
        if (questions.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Failed to generate questions. Please try again.");
            return "redirect:/practice/start";
        }

        // Set topics covered
        Set<String> topics = questions.stream()
            .map(PracticeQuestion::getTopic)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        practiceQuiz.setTopics(String.join(", ", topics));

        // Save quiz with questions
        practiceQuiz = practiceQuizRepository.save(practiceQuiz);
        for (PracticeQuestion question : questions) {
            question.setPracticeQuiz(practiceQuiz);
            practiceQuestionRepository.save(question);
        }

        redirectAttributes.addFlashAttribute("message", "Practice quiz started! Answer all 10 questions.");
        return "redirect:/practice/take/" + practiceQuiz.getId();
    }

    /**
     * Show practice quiz questions
     */
    @GetMapping("/take/{quizId}")
    public String takePracticeQuiz(@PathVariable Long quizId, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        PracticeQuiz practiceQuiz = practiceQuizRepository.findById(quizId).orElse(null);
        if (practiceQuiz == null || !practiceQuiz.getUser().getId().equals(user.getId())) {
            return "redirect:/practice/start";
        }

        List<PracticeQuestion> questions = practiceQuestionRepository.findByPracticeQuizOrderByQuestionNumberAsc(practiceQuiz);
        if (questions.isEmpty()) {
            return "redirect:/practice/start";
        }

        model.addAttribute("practiceQuiz", practiceQuiz);
        model.addAttribute("questions", questions);
        return "practice_take";
    }

    /**
     * Submit practice quiz answers
     */
    @PostMapping("/submit/{quizId}")
    public String submitPracticeQuiz(@PathVariable Long quizId,
                                     @RequestParam Map<String, String> form,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        PracticeQuiz practiceQuiz = practiceQuizRepository.findById(quizId).orElse(null);
        if (practiceQuiz == null || !practiceQuiz.getUser().getId().equals(user.getId())) {
            return "redirect:/practice/start";
        }

        List<PracticeQuestion> questions = practiceQuestionRepository.findByPracticeQuizOrderByQuestionNumberAsc(practiceQuiz);
        
        // Create practice attempt
        PracticeAttempt attempt = new PracticeAttempt();
        attempt.setUser(user);
        attempt.setPracticeQuiz(practiceQuiz);
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setCompletedAt(LocalDateTime.now());
        attempt.setTotalQuestions(questions.size());

        int correctCount = 0;
        List<PracticeAnswer> answers = new ArrayList<>();

        // Evaluate each answer
        for (PracticeQuestion question : questions) {
            PracticeAnswer answer = new PracticeAnswer();
            answer.setPracticeAttempt(attempt);
            answer.setQuestion(question);
            
            String selectedOption = form.get("q_" + question.getId());
            answer.setSelectedOption(selectedOption);
            
            // Handle null selectedOption (unanswered question)
            boolean isCorrect = false;
            if (selectedOption != null && question.getCorrectOption() != null) {
                isCorrect = question.getCorrectOption().equalsIgnoreCase(selectedOption);
            }
            answer.setIsCorrect(isCorrect);
            
            if (isCorrect) {
                correctCount++;
            }
            
            answers.add(answer);
        }

        // Calculate score
        int score = questions.isEmpty() ? 0 : (int) Math.round((correctCount * 100.0) / questions.size());
        attempt.setScore(score);
        attempt.setCorrectAnswers(correctCount);
        
        // Generate feedback
        String feedback = generateFeedback(score);
        attempt.setFeedback(feedback);

        // Save attempt and answers
        attempt = practiceAttemptRepository.save(attempt);
        for (PracticeAnswer answer : answers) {
            answer.setPracticeAttempt(attempt);
            practiceAnswerRepository.save(answer);
        }

        // Create a map of question ID to answer for easier lookup in template
        Map<Long, PracticeAnswer> answerMap = new HashMap<>();
        for (PracticeAnswer answer : answers) {
            answerMap.put(answer.getQuestion().getId(), answer);
        }

        model.addAttribute("practiceQuiz", practiceQuiz);
        model.addAttribute("attempt", attempt);
        model.addAttribute("questions", questions);
        model.addAttribute("answers", answers);
        model.addAttribute("answerMap", answerMap);
        model.addAttribute("score", score);
        model.addAttribute("correctCount", correctCount);
        model.addAttribute("totalQuestions", questions.size());

        return "practice_result";
    }

    /**
     * Show practice history
     */
    @GetMapping("/history")
    public String showPracticeHistory(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        List<PracticeAttempt> attempts = practiceAttemptRepository.findByUserOrderByCompletedAtDesc(user);
        
        // Calculate statistics
        long passedCount = attempts.stream()
            .filter(a -> a.getScore() != null && a.getScore() >= 60)
            .count();
        
        double avgScore = attempts.stream()
            .filter(a -> a.getScore() != null)
            .mapToInt(PracticeAttempt::getScore)
            .average()
            .orElse(0.0);
        
        model.addAttribute("attempts", attempts);
        model.addAttribute("totalAttempts", attempts.size());
        model.addAttribute("passedCount", passedCount);
        model.addAttribute("averageScore", (int) Math.round(avgScore));

        return "practice_history";
    }

    /**
     * View detailed result of a practice attempt
     */
    @GetMapping("/result/{attemptId}")
    public String viewPracticeResult(@PathVariable Long attemptId, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        PracticeAttempt attempt = practiceAttemptRepository.findById(attemptId).orElse(null);
        if (attempt == null || !attempt.getUser().getId().equals(user.getId())) {
            return "redirect:/practice/history";
        }

        List<PracticeAnswer> answers = practiceAnswerRepository.findByPracticeAttemptOrderByIdAsc(attempt);
        // Get questions from the practice quiz to maintain proper order
        List<PracticeQuestion> questions = practiceQuestionRepository.findByPracticeQuizOrderByQuestionNumberAsc(attempt.getPracticeQuiz());
        
        // If questions list is empty, fall back to getting from answers
        if (questions.isEmpty()) {
            questions = answers.stream()
                .map(PracticeAnswer::getQuestion)
                .collect(Collectors.toList());
        }

        // Create a map of question ID to answer for easier lookup in template
        Map<Long, PracticeAnswer> answerMap = new HashMap<>();
        for (PracticeAnswer answer : answers) {
            answerMap.put(answer.getQuestion().getId(), answer);
        }

        model.addAttribute("practiceQuiz", attempt.getPracticeQuiz());
        model.addAttribute("attempt", attempt);
        model.addAttribute("questions", questions);
        model.addAttribute("answers", answers);
        model.addAttribute("answerMap", answerMap);
        model.addAttribute("score", attempt.getScore());
        model.addAttribute("correctCount", attempt.getCorrectAnswers());
        model.addAttribute("totalQuestions", attempt.getTotalQuestions());

        return "practice_result";
    }

    /**
     * Generate feedback based on score
     */
    private String generateFeedback(int score) {
        if (score >= 90) {
            return "Excellent! You have a strong understanding of the topics. Keep practicing to maintain your skills.";
        } else if (score >= 75) {
            return "Great job! You're doing well. Review the incorrect answers to improve further.";
        } else if (score >= 60) {
            return "Good attempt! You have a decent understanding. Focus on the areas where you made mistakes.";
        } else if (score >= 40) {
            return "Keep practicing! Review the concepts you missed and try again.";
        } else {
            return "Don't give up! Study the topics more and take another practice quiz to improve.";
        }
    }
}

