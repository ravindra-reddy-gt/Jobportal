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
import com.sarthakab.jobportal.model.QuizQuestion;
import com.sarthakab.jobportal.repository.QuizQuestionRepository;
import com.sarthakab.jobportal.repository.QuizAttemptRepository;
import com.sarthakab.jobportal.model.QuizAttempt;
import com.sarthakab.jobportal.repository.QuizRepository;

@Controller
@RequestMapping("/hr/quizzes")
public class HrQuizController {

    private final QuizRepository quizzes;
    private final QuizQuestionRepository questions;
    private final QuizAttemptRepository attempts;

    public HrQuizController(QuizRepository quizzes, QuizQuestionRepository questions, QuizAttemptRepository attempts) {
        this.quizzes = quizzes;
        this.questions = questions;
        this.attempts = attempts;
    }

    @GetMapping
    public String list(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth != null ? auth.getName() : null;
        List<Quiz> mine = (email != null) ? quizzes.findByCreatedBy(email) : List.of();
        // Build attempts and averages per quiz
        java.util.Map<Long, Integer> avgScores = new java.util.HashMap<>();
        java.util.Map<Long, Integer> attemptCounts = new java.util.HashMap<>();
        for (Quiz q : mine) {
            var list = attempts.findByQuizId(q.getId());
            attemptCounts.put(q.getId(), list.size());
            int avg = list.isEmpty() ? 0 : (int)Math.round(list.stream().mapToInt(a -> a.getScore() == null ? 0 : a.getScore()).average().orElse(0));
            avgScores.put(q.getId(), avg);
        }
        model.addAttribute("quizzes", mine);
        model.addAttribute("attemptCounts", attemptCounts);
        model.addAttribute("avgScores", avgScores);
        return "hr_quizzes";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(value="job", required=false) Integer jobId, Model model) {
        model.addAttribute("jobPostId", jobId);
        return "hr_quiz_new";
    }

    @PostMapping
    public String create(@RequestParam("title") String title,
                         @RequestParam("jobPostId") Integer jobPostId,
                         RedirectAttributes ra) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth != null ? auth.getName() : null;
        Quiz q = new Quiz();
        q.setTitle(title);
        q.setJobPostId(jobPostId);
        q.setCreatedBy(email);
        q = quizzes.save(q);
        ra.addFlashAttribute("message", "Quiz created. Add questions now.");
        return "redirect:/hr/quizzes/" + q.getId() + "/questions";
    }

    @GetMapping("/{id}/questions")
    public String questions(@PathVariable("id") Long id, Model model) {
        Quiz quiz = quizzes.findById(id).orElse(null);
        if (quiz == null) return "redirect:/hr/quizzes";
        List<QuizQuestion> qs = questions.findByQuizId(id);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", qs);
        return "hr_quiz_questions";
    }

    @PostMapping("/{id}/questions")
    public String addQuestion(@PathVariable("id") Long id,
                              @RequestParam("text") String text,
                              @RequestParam("optionA") String optionA,
                              @RequestParam("optionB") String optionB,
                              @RequestParam("optionC") String optionC,
                              @RequestParam("optionD") String optionD,
                              @RequestParam("correctOption") String correctOption,
                              RedirectAttributes ra) {
        Quiz quiz = quizzes.findById(id).orElse(null);
        if (quiz == null) return "redirect:/hr/quizzes";
        QuizQuestion qq = new QuizQuestion();
        qq.setQuizId(id);
        qq.setText(text);
        qq.setOptionA(optionA);
        qq.setOptionB(optionB);
        qq.setOptionC(optionC);
        qq.setOptionD(optionD);
        qq.setCorrectOption(correctOption);
        questions.save(qq);
        ra.addFlashAttribute("message", "Question added.");
        return "redirect:/hr/quizzes/" + id + "/questions";
    }

    @PostMapping("/{id}/delete")
    public String deleteQuiz(@PathVariable("id") Long id, RedirectAttributes ra) {
        Quiz quiz = quizzes.findById(id).orElse(null);
        if (quiz != null) {
            // Delete all questions first
            List<QuizQuestion> qs = questions.findByQuizId(id);
            if (!qs.isEmpty()) questions.deleteAll(qs);
            quizzes.delete(quiz);
            ra.addFlashAttribute("message", "Quiz deleted.");
        }
        return "redirect:/hr/quizzes";
    }

    @PostMapping("/{quizId}/questions/{qid}/delete")
    public String deleteQuestion(@PathVariable Long quizId, @PathVariable Long qid, RedirectAttributes ra) {
        if (questions.existsById(qid)) {
            questions.deleteById(qid);
            ra.addFlashAttribute("message", "Question deleted.");
        }
        return "redirect:/hr/quizzes/" + quizId + "/questions";
    }

    @GetMapping("/{quizId}/questions/{qid}/edit")
    public String editQuestionForm(@PathVariable Long quizId, @PathVariable Long qid, Model model) {
        Quiz quiz = quizzes.findById(quizId).orElse(null);
        if (quiz == null) return "redirect:/hr/quizzes";
        QuizQuestion q = questions.findById(qid).orElse(null);
        if (q == null) return "redirect:/hr/quizzes/" + quizId + "/questions";
        model.addAttribute("quiz", quiz);
        model.addAttribute("question", q);
        return "hr_quiz_question_edit";
    }

    @PostMapping("/{quizId}/questions/{qid}/edit")
    public String editQuestion(@PathVariable Long quizId,
                               @PathVariable Long qid,
                               @RequestParam("text") String text,
                               @RequestParam("optionA") String optionA,
                               @RequestParam("optionB") String optionB,
                               @RequestParam("optionC") String optionC,
                               @RequestParam("optionD") String optionD,
                               @RequestParam("correctOption") String correctOption,
                               RedirectAttributes ra) {
        QuizQuestion q = questions.findById(qid).orElse(null);
        if (q != null) {
            q.setText(text);
            q.setOptionA(optionA);
            q.setOptionB(optionB);
            q.setOptionC(optionC);
            q.setOptionD(optionD);
            q.setCorrectOption(correctOption);
            questions.save(q);
            ra.addFlashAttribute("message", "Question updated.");
        }
        return "redirect:/hr/quizzes/" + quizId + "/questions";
    }

    @GetMapping("/{id}/attempts")
    public String attempts(@PathVariable("id") Long id, Model model) {
        Quiz quiz = quizzes.findById(id).orElse(null);
        if (quiz == null) return "redirect:/hr/quizzes";
        List<QuizAttempt> list = attempts.findByQuizId(id);
        int avg = list.isEmpty() ? 0 : (int) Math.round(list.stream()
                .mapToInt(a -> a.getScore() == null ? 0 : a.getScore())
                .average().orElse(0));
        model.addAttribute("quiz", quiz);
        model.addAttribute("attempts", list);
        model.addAttribute("avgScore", avg);
        return "hr_quiz_attempts";
    }

    @PostMapping("/{quizId}/attempts/{attemptId}/tips")
    public String saveTips(@PathVariable Long quizId,
                           @PathVariable Long attemptId,
                           @RequestParam("tips") String tips,
                           RedirectAttributes ra) {
        var opt = attempts.findById(attemptId);
        if (opt.isPresent()) {
            QuizAttempt a = opt.get();
            a.setTips(tips);
            attempts.save(a);
            ra.addFlashAttribute("message", "Tips saved.");
        }
        return "redirect:/hr/quizzes/" + quizId + "/attempts";
    }
}
