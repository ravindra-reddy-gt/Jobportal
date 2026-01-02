package com.sarthakab.jobportal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.UserRepository;

@Controller
@RequestMapping
public class UserController {

    private final UserRepository users;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public UserController(UserRepository users) {
        this.users = users;
    }

    @PostMapping("/user/upload-resume")
    public String uploadResume(@RequestParam("resume") MultipartFile resume,
                               RedirectAttributes ra) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            ra.addFlashAttribute("message", "Please login to upload your resume.");
            return "redirect:/login";
        }
        User user = users.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            ra.addFlashAttribute("message", "User not found.");
            return "redirect:/login";
        }

        if (resume == null || resume.isEmpty()) {
            ra.addFlashAttribute("message", "Please select a PDF file to upload.");
            return "redirect:/dashboard/user";
        }

        String original = resume.getOriginalFilename() == null ? "resume.pdf" : Paths.get(resume.getOriginalFilename()).getFileName().toString();
        String lower = original.toLowerCase();
        String contentType = resume.getContentType() == null ? "" : resume.getContentType().toLowerCase();
        boolean looksPdf = lower.endsWith(".pdf") || contentType.equals("application/pdf");
        if (!looksPdf) {
            ra.addFlashAttribute("message", "Only PDF resumes are accepted.");
            return "redirect:/dashboard/user";
        }

        try {
            Path dir = Paths.get(uploadDir);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
            String stored = UUID.randomUUID().toString().replace("-", "") + ".pdf";
            Path target = dir.resolve(stored);
            Files.copy(resume.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            user.setResumePath(stored);
            user.setResumeOriginalName(original);
            user.setResumeContentType("application/pdf");
            users.save(user);

            ra.addFlashAttribute("message", "Resume uploaded successfully.");
        } catch (IOException e) {
            ra.addFlashAttribute("message", "Failed to store resume. Please try again.");
        }

        return "redirect:/dashboard/user";
    }

    @PostMapping("/user/remove-resume")
    public String removeResume(RedirectAttributes ra) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            ra.addFlashAttribute("message", "Please login.");
            return "redirect:/login";
        }
        User user = users.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            ra.addFlashAttribute("message", "User not found.");
            return "redirect:/dashboard/user";
        }
        // delete stored file if exists
        if (user.getResumePath() != null) {
            try {
                Path p = Paths.get(uploadDir).resolve(user.getResumePath());
                Files.deleteIfExists(p);
            } catch (Exception ignore) {}
        }
        user.setResumePath(null);
        user.setResumeOriginalName(null);
        user.setResumeContentType(null);
        users.save(user);
        ra.addFlashAttribute("message", "Resume removed.");
        return "redirect:/dashboard/user";
    }
}
