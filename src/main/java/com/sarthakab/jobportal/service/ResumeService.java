package com.sarthakab.jobportal.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import com.sarthakab.jobportal.model.Resume;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.ResumeRepository;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Hashtable;
import java.util.Optional;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Value("${app.resume.dir:resumes}")
    private String resumeDir;

    @Value("${app.base.url:http://localhost:8081}")
    private String baseUrl;

    public ResumeService(ResumeRepository resumeRepository) {
        this.resumeRepository = resumeRepository;
    }

    @Transactional
    public Resume saveOrUpdateResume(Resume resume) {
        // Check if user already has a resume
        Optional<Resume> existingResume = resumeRepository.findByUser(resume.getUser());
        
        if (existingResume.isPresent()) {
            Resume existing = existingResume.get();
            // Update existing resume
            existing.setFullName(resume.getFullName());
            existing.setEmail(resume.getEmail());
            existing.setPhone(resume.getPhone());
            existing.setCareerObjective(resume.getCareerObjective());
            existing.setEducation(resume.getEducation());
            existing.setSkills(resume.getSkills());
            existing.setWorkExperience(resume.getWorkExperience());
            existing.setProjects(resume.getProjects());
            existing.setAchievements(resume.getAchievements());
            
            // Delete old PDF if exists
            if (existing.getFilePath() != null) {
                try {
                    Path oldPdfPath = Paths.get(uploadDir, resumeDir, existing.getFilePath());
                    Files.deleteIfExists(oldPdfPath);
                } catch (IOException e) {
                    // Log error but continue
                    System.err.println("Failed to delete old PDF: " + e.getMessage());
                }
            }
            
            resume = existing;
        }
        
        return resumeRepository.save(resume);
    }

    public String generatePDF(Resume resume) throws IOException, DocumentException {
        // Create resume directory if it doesn't exist
        Path resumePath = Paths.get(uploadDir, resumeDir);
        if (!Files.exists(resumePath)) {
            Files.createDirectories(resumePath);
        }

        // Generate filename using userId format: {userId}_resume.pdf
        Long userId = resume.getUser().getId();
        String filename = userId + "_resume.pdf";
        Path pdfPath = resumePath.resolve(filename);

        // Create PDF document
        Document document = new Document(PageSize.A4);
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(pdfPath.toFile()));
        document.open();

        try {
            // Set professional margins (0.75 inch on sides, 1 inch top/bottom)
            document.setMargins(72, 72, 54, 54);
            
            // Add spacing at top
            document.add(new Paragraph(" "));
            
            // Title - Name (Large, Bold, Centered, Times New Roman)
            Font titleFont = FontFactory.getFont(FontFactory.TIMES_BOLD, 26, Color.BLACK);
            Paragraph title = new Paragraph(resume.getFullName().toUpperCase(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(6);
            document.add(title);

            // Contact Information (Centered, professional format)
            Font contactFont = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10, Color.BLACK);
            Paragraph contact = new Paragraph();
            contact.setAlignment(Element.ALIGN_CENTER);
            contact.add(new Chunk(resume.getEmail(), contactFont));
            if (resume.getPhone() != null && !resume.getPhone().trim().isEmpty()) {
                contact.add(new Chunk("  |  " + resume.getPhone(), contactFont));
            }
            contact.setSpacingAfter(18);
            document.add(contact);

            // Professional divider line (thinner, more elegant)
            Paragraph divider = new Paragraph();
            divider.add(new Chunk("________________________________________________________________________________", 
                FontFactory.getFont(FontFactory.TIMES_ROMAN, 8, new Color(100, 100, 100))));
            divider.setSpacingAfter(12);
            document.add(divider);

            // Career Objective
            if (resume.getCareerObjective() != null && !resume.getCareerObjective().trim().isEmpty()) {
                addProfessionalSection(document, "CAREER OBJECTIVE", resume.getCareerObjective());
            }

            // Education
            if (resume.getEducation() != null && !resume.getEducation().trim().isEmpty()) {
                addProfessionalSection(document, "EDUCATION", resume.getEducation());
            }

            // Work Experience
            if (resume.getWorkExperience() != null && !resume.getWorkExperience().trim().isEmpty()) {
                addProfessionalSection(document, "WORK EXPERIENCE", resume.getWorkExperience());
            }

            // Skills
            if (resume.getSkills() != null && !resume.getSkills().trim().isEmpty()) {
                addProfessionalSection(document, "TECHNICAL SKILLS", resume.getSkills());
            }

            // Projects
            if (resume.getProjects() != null && !resume.getProjects().trim().isEmpty()) {
                addProfessionalSection(document, "PROJECTS", resume.getProjects());
            }

            // Achievements
            if (resume.getAchievements() != null && !resume.getAchievements().trim().isEmpty()) {
                addProfessionalSection(document, "ACHIEVEMENTS", resume.getAchievements());
            }

        } finally {
            document.close();
        }

        // Save file path to resume
        resume.setFilePath(filename);
        resumeRepository.save(resume);

        return filename;
    }

    private void addSection(Document document, String sectionTitle, String content) throws DocumentException {
        // Section Title
        Font sectionFont = FontFactory.getFont(FontFactory.TIMES_BOLD, 14, Color.BLACK);
        Paragraph section = new Paragraph(sectionTitle, sectionFont);
        section.setSpacingBefore(15);
        section.setSpacingAfter(8);
        document.add(section);

        // Section Content
        Font contentFont = FontFactory.getFont(FontFactory.TIMES_ROMAN, 11, Color.BLACK);
        Paragraph paragraph = new Paragraph(content, contentFont);
        paragraph.setSpacingAfter(10);
        document.add(paragraph);
    }

    private void addProfessionalSection(Document document, String sectionTitle, String content) throws DocumentException {
        // Section Title - Bold, Uppercase, Times New Roman with better spacing
        Font sectionFont = FontFactory.getFont(FontFactory.TIMES_BOLD, 12, Color.BLACK);
        Paragraph section = new Paragraph(sectionTitle.toUpperCase(), sectionFont);
        section.setSpacingBefore(16);
        section.setSpacingAfter(4);
        document.add(section);

        // Subtle underline for section title (more professional)
        Paragraph underline = new Paragraph();
        underline.add(new Chunk("____________________________________________________________", 
            FontFactory.getFont(FontFactory.TIMES_ROMAN, 7, new Color(150, 150, 150))));
        underline.setSpacingAfter(8);
        document.add(underline);

        // Section Content - Professional formatting with Times New Roman
        Font contentFont = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10.5f, Color.BLACK);
        Font boldContentFont = FontFactory.getFont(FontFactory.TIMES_BOLD, 10.5f, Color.BLACK);
        
        // Split content by newlines and format professionally
        String[] lines = content.split("\n");
        boolean isFirstLine = true;
        
        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty()) {
                // Check if line starts with bullet, dash, asterisk, or number
                boolean isBulletPoint = line.startsWith("•") || line.startsWith("-") || 
                                       line.startsWith("*") || 
                                       (line.length() > 2 && Character.isDigit(line.charAt(0)) && line.charAt(1) == '.');
                
                if (isBulletPoint) {
                    // Bullet point formatting with proper indentation
                    Paragraph para = new Paragraph();
                    para.setIndentationLeft(20);
                    para.setSpacingAfter(4);
                    para.setLeading(13); // Line spacing
                    
                    // Clean up the line (remove existing bullet/dash/asterisk if present)
                    String cleanLine = line;
                    if (line.startsWith("•")) {
                        cleanLine = line.substring(1).trim();
                        para.add(new Chunk("• ", boldContentFont));
                    } else if (line.startsWith("-")) {
                        cleanLine = line.substring(1).trim();
                        para.add(new Chunk("• ", boldContentFont));
                    } else if (line.startsWith("*")) {
                        cleanLine = line.substring(1).trim();
                        para.add(new Chunk("• ", boldContentFont));
                    } else if (line.length() > 2 && Character.isDigit(line.charAt(0)) && line.charAt(1) == '.') {
                        // Numbered list - keep the number
                        int dotIndex = line.indexOf('.');
                        cleanLine = line.substring(dotIndex + 1).trim();
                        para.add(new Chunk(line.substring(0, dotIndex + 1) + " ", boldContentFont));
                    }
                    
                    para.add(new Chunk(cleanLine, contentFont));
                    document.add(para);
                } else {
                    // Regular paragraph with proper spacing and left alignment (more readable than justified)
                    Paragraph para = new Paragraph(line, contentFont);
                    para.setSpacingAfter(isFirstLine ? 7 : 5);
                    para.setFirstLineIndent(0);
                    para.setAlignment(Element.ALIGN_LEFT);
                    para.setLeading(13); // Line spacing for readability
                    document.add(para);
                    isFirstLine = false;
                }
            }
        }
        
        // Add minimal spacing after section
        document.add(new Paragraph(" "));
    }

    /**
     * Generate QR code as BufferedImage (for display on web page)
     */
    public BufferedImage generateQRCodeImage(String url, int width, int height) {
        try {
            return generateQRCode(url, width, height);
        } catch (WriterException e) {
            System.err.println("Failed to generate QR code: " + e.getMessage());
            return null;
        }
    }

    /**
     * Get public URL for a resume PDF
     */
    public String getPublicResumeUrl(String filename) {
        return baseUrl + "/resumes/" + filename;
    }

    /**
     * Generate QR code as BufferedImage (private helper method)
     */
    private BufferedImage generateQRCode(String text, int width, int height) throws WriterException {
        Hashtable<EncodeHintType, Object> hintMap = new Hashtable<>();
        hintMap.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
        hintMap.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hintMap.put(EncodeHintType.MARGIN, 1); // Quiet zone

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height, hintMap);

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        image.createGraphics();

        Graphics2D graphics = (Graphics2D) image.getGraphics();
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, width, height);
        graphics.setColor(Color.BLACK);

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (bitMatrix.get(i, j)) {
                    graphics.fillRect(i, j, 1, 1);
                }
            }
        }

        return image;
    }

    @Transactional
    public void deleteResume(User user) {
        Optional<Resume> resumeOpt = resumeRepository.findByUser(user);
        if (resumeOpt.isPresent()) {
            Resume resume = resumeOpt.get();
            // Delete PDF file
            if (resume.getFilePath() != null) {
                try {
                    Path pdfPath = Paths.get(uploadDir, resumeDir, resume.getFilePath());
                    Files.deleteIfExists(pdfPath);
                } catch (IOException e) {
                    System.err.println("Failed to delete PDF: " + e.getMessage());
                }
            }
            // Delete from database
            resumeRepository.delete(resume);
        }
    }
}


