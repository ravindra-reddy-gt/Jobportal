package com.sarthakab.jobportal;

import com.sarthakab.jobportal.model.Resume;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.ResumeRepository;
import com.sarthakab.jobportal.repository.UserRepository;
import com.sarthakab.jobportal.service.ResumeService;
import com.sarthakab.jobportal.service.ResumeParserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Optional;
import javax.imageio.ImageIO;

@Controller
@RequestMapping("/resume")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ResumeParserService resumeParserService;

    @org.springframework.beans.factory.annotation.Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @org.springframework.beans.factory.annotation.Value("${app.resume.dir:resumes}")
    private String resumeDir;

    @GetMapping("/build")
    public String showResumeForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        // Check if user already has a resume
        Optional<Resume> existingResume = resumeRepository.findByUser(user);
        Resume resume = existingResume.orElse(new Resume());
        
        // Pre-populate with user data if new
        if (resume.getId() == null) {
            resume.setFullName(user.getFullName() != null ? user.getFullName() : "");
            resume.setEmail(user.getEmail());
        }

        model.addAttribute("resume", resume);
        model.addAttribute("isEdit", existingResume.isPresent());
        return "resume_form";
    }

    @PostMapping("/generate")
    public String generateResume(@Valid @ModelAttribute Resume resume,
                                  @RequestParam(value = "education", required = false) String[] educationArray,
                                  @RequestParam(value = "workExperience", required = false) String[] workExperienceArray,
                                  @RequestParam(value = "projects", required = false) String[] projectsArray,
                                  BindingResult bindingResult,
                                  RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "User not found.");
            return "redirect:/login";
        }

        // Format education data
        if (educationArray != null && educationArray.length > 0) {
            resume.setEducation(String.join("\n", educationArray));
        }

        // Format work experience data
        if (workExperienceArray != null && workExperienceArray.length > 0) {
            resume.setWorkExperience(String.join("\n\n", workExperienceArray));
        }

        // Format projects data
        if (projectsArray != null && projectsArray.length > 0) {
            resume.setProjects(String.join("\n\n", projectsArray));
        }

        if (bindingResult.hasErrors()) {
            return "resume_form";
        }

        try {
            // Set user
            resume.setUser(user);

            // Save resume data
            Resume savedResume = resumeService.saveOrUpdateResume(resume);

            // Extract skills from resume for practice quiz generation
            try {
                java.util.List<String> extractedSkills = resumeParserService.extractSkills(savedResume);
                System.out.println("[ResumeController] Extracted skills: " + extractedSkills);
                // Skills are now available for practice quiz generation
            } catch (Exception e) {
                System.err.println("[ResumeController] Error extracting skills: " + e.getMessage());
                // Continue even if skill extraction fails
            }

            // Generate PDF
            String filename = resumeService.generatePDF(savedResume);

            redirectAttributes.addFlashAttribute("success", "Resume generated successfully!");
            redirectAttributes.addFlashAttribute("resumeId", savedResume.getId());
            redirectAttributes.addFlashAttribute("filename", filename);

            return "redirect:/resume/success";
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Failed to generate resume: " + e.getMessage());
            return "redirect:/resume/build";
        }
    }

    @GetMapping("/success")
    public String showSuccessPage(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        Optional<Resume> resumeOpt = resumeRepository.findByUser(user);
        if (resumeOpt.isPresent()) {
            Resume resume = resumeOpt.get();
            model.addAttribute("resume", resume);
            model.addAttribute("downloadUrl", "/resume/download/" + resume.getId());
            model.addAttribute("previewUrl", "/resume/preview/" + resume.getId());
            
            // Generate QR code for the resume
            if (resume.getFilePath() != null) {
                String publicUrl = resumeService.getPublicResumeUrl(resume.getFilePath());
                BufferedImage qrCodeImage = resumeService.generateQRCodeImage(publicUrl, 200, 200);
                
                if (qrCodeImage != null) {
                    try {
                        // Convert BufferedImage to Base64 string for display in HTML
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        ImageIO.write(qrCodeImage, "png", baos);
                        byte[] imageBytes = baos.toByteArray();
                        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
                        model.addAttribute("qrCodeImage", "data:image/png;base64," + base64Image);
                        model.addAttribute("qrCodeUrl", publicUrl);
                    } catch (Exception e) {
                        System.err.println("Failed to convert QR code to base64: " + e.getMessage());
                    }
                }
            }
        }

        return "resume_success";
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED).build();
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED).build();
        }

        Optional<Resume> resumeOpt = resumeRepository.findById(id);
        if (resumeOpt.isEmpty() || !resumeOpt.get().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND).build();
        }

        Resume resume = resumeOpt.get();
        if (resume.getFilePath() == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND).build();
        }

        try {
            Path filePath = Paths.get(uploadDir, resumeDir, resume.getFilePath());
            File file = filePath.toFile();

            if (!file.exists()) {
                return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND).build();
            }

            Resource resource = new FileSystemResource(file);
            String contentType = Files.probeContentType(filePath);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType != null ? contentType : "application/pdf"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resume.getFilePath() + "\"")
                    .body(resource);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/preview/{id}")
    public ResponseEntity<Resource> previewResume(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED).build();
        }

        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.UNAUTHORIZED).build();
        }

        Optional<Resume> resumeOpt = resumeRepository.findById(id);
        if (resumeOpt.isEmpty() || !resumeOpt.get().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND).build();
        }

        Resume resume = resumeOpt.get();
        if (resume.getFilePath() == null) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND).build();
        }

        try {
            Path filePath = Paths.get(uploadDir, resumeDir, resume.getFilePath());
            File file = filePath.toFile();

            if (!file.exists()) {
                return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND).build();
            }

            Resource resource = new FileSystemResource(file);
            String contentType = Files.probeContentType(filePath);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType != null ? contentType : "application/pdf"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resume.getFilePath() + "\"")
                    .body(resource);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Public endpoint to serve resume PDFs (for QR code access)
     * Format: /resumes/{userId}_resume.pdf
     */
    @GetMapping("/resumes/{filename:.+}")
    public ResponseEntity<Resource> getPublicResume(@PathVariable String filename) {
        try {
            // Validate filename format (should be {userId}_resume.pdf)
            if (!filename.endsWith("_resume.pdf")) {
                return ResponseEntity.status(org.springframework.http.HttpStatus.BAD_REQUEST).build();
            }

            Path filePath = Paths.get(uploadDir, resumeDir, filename);
            File file = filePath.toFile();

            if (!file.exists()) {
                return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND).build();
            }

            Resource resource = new FileSystemResource(file);
            String contentType = Files.probeContentType(filePath);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType != null ? contentType : "application/pdf"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

