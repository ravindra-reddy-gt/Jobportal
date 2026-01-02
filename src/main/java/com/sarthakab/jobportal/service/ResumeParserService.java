package com.sarthakab.jobportal.service;

import com.sarthakab.jobportal.model.Resume;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Service to extract skills, programming languages, and education details from resume
 */
@Service
public class ResumeParserService {

    // Common programming languages and technologies
    private static final Set<String> PROGRAMMING_LANGUAGES = Set.of(
        "java", "python", "javascript", "typescript", "c++", "c#", "c", "php", "ruby", "go", "rust",
        "swift", "kotlin", "scala", "r", "matlab", "perl", "html", "css", "sql", "nosql"
    );

    // Frontend technologies
    private static final Set<String> FRONTEND_TECH = Set.of(
        "html", "css", "javascript", "react", "angular", "vue", "bootstrap", "tailwind", "sass", "less",
        "jquery", "typescript", "next.js", "nuxt.js", "webpack", "vite", "redux", "mobx"
    );

    // Backend technologies
    private static final Set<String> BACKEND_TECH = Set.of(
        "java", "spring", "spring boot", "python", "django", "flask", "fastapi", "node.js", "express",
        "php", "laravel", "ruby", "rails", "go", "gin", "rust", "actix", "c#", ".net", "asp.net"
    );

    // Database technologies
    private static final Set<String> DATABASE_TECH = Set.of(
        "mysql", "postgresql", "mongodb", "redis", "oracle", "sql server", "sqlite", "cassandra",
        "elasticsearch", "dynamodb", "firebase", "supabase"
    );

    // Core CS topics
    private static final Set<String> CORE_CS_TOPICS = Set.of(
        "oops", "object oriented programming", "data structures", "algorithms", "dsa",
        "operating systems", "os", "database management", "dbms", "computer networks",
        "networking", "system design", "software engineering", "compiler design"
    );

    /**
     * Extract skills from resume
     * @param resume The resume object
     * @return List of extracted skills
     */
    public List<String> extractSkills(Resume resume) {
        Set<String> skills = new HashSet<>();
        
        // Extract from skills field
        if (resume.getSkills() != null && !resume.getSkills().trim().isEmpty()) {
            String[] skillArray = resume.getSkills().split("[,\\n;]");
            for (String skill : skillArray) {
                String cleaned = cleanSkill(skill);
                if (!cleaned.isEmpty()) {
                    skills.add(cleaned.toLowerCase());
                }
            }
        }
        
        // Extract from education field
        if (resume.getEducation() != null) {
            extractFromText(resume.getEducation(), skills);
        }
        
        // Extract from work experience
        if (resume.getWorkExperience() != null) {
            extractFromText(resume.getWorkExperience(), skills);
        }
        
        // Extract from projects
        if (resume.getProjects() != null) {
            extractFromText(resume.getProjects(), skills);
        }
        
        // Extract from career objective
        if (resume.getCareerObjective() != null) {
            extractFromText(resume.getCareerObjective(), skills);
        }
        
        return new ArrayList<>(skills);
    }

    /**
     * Extract skills from text content
     */
    private void extractFromText(String text, Set<String> skills) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        
        String lowerText = text.toLowerCase();
        
        // Check for programming languages
        for (String lang : PROGRAMMING_LANGUAGES) {
            if (lowerText.contains(lang)) {
                skills.add(lang);
            }
        }
        
        // Check for frontend tech
        for (String tech : FRONTEND_TECH) {
            if (lowerText.contains(tech)) {
                skills.add(tech);
            }
        }
        
        // Check for backend tech
        for (String tech : BACKEND_TECH) {
            if (lowerText.contains(tech)) {
                skills.add(tech);
            }
        }
        
        // Check for database tech
        for (String tech : DATABASE_TECH) {
            if (lowerText.contains(tech)) {
                skills.add(tech);
            }
        }
        
        // Check for core CS topics
        for (String topic : CORE_CS_TOPICS) {
            if (lowerText.contains(topic)) {
                skills.add(topic);
            }
        }
        
        // Extract department/education keywords
        Pattern deptPattern = Pattern.compile("\\b(cse|cs|it|ece|eee|me|ce|ai|ml|data science|computer science|information technology)\\b", Pattern.CASE_INSENSITIVE);
        if (deptPattern.matcher(text).find()) {
            skills.add("computer science");
        }
    }

    /**
     * Clean and normalize skill string
     */
    private String cleanSkill(String skill) {
        if (skill == null) {
            return "";
        }
        return skill.trim()
            .replaceAll("[^a-zA-Z0-9\\s+#.]", "")
            .replaceAll("\\s+", " ")
            .trim();
    }

    /**
     * Categorize skills into Frontend, Backend, Database, and Core CS
     */
    public Map<String, List<String>> categorizeSkills(List<String> skills) {
        Map<String, List<String>> categorized = new HashMap<>();
        categorized.put("Frontend", new ArrayList<>());
        categorized.put("Backend", new ArrayList<>());
        categorized.put("Database", new ArrayList<>());
        categorized.put("Core CS", new ArrayList<>());
        
        for (String skill : skills) {
            String lowerSkill = skill.toLowerCase();
            if (FRONTEND_TECH.contains(lowerSkill)) {
                categorized.get("Frontend").add(skill);
            } else if (BACKEND_TECH.contains(lowerSkill)) {
                categorized.get("Backend").add(skill);
            } else if (DATABASE_TECH.contains(lowerSkill)) {
                categorized.get("Database").add(skill);
            } else if (CORE_CS_TOPICS.contains(lowerSkill)) {
                categorized.get("Core CS").add(skill);
            }
        }
        
        return categorized;
    }

    /**
     * Get education department from resume
     */
    public String extractEducationDepartment(Resume resume) {
        if (resume.getEducation() == null) {
            return null;
        }
        
        Pattern deptPattern = Pattern.compile("\\b(cse|cs|it|ece|eee|me|ce|ai|ml|data science|computer science|information technology)\\s*(department|dept)?", Pattern.CASE_INSENSITIVE);
        java.util.regex.Matcher matcher = deptPattern.matcher(resume.getEducation());
        if (matcher.find()) {
            return matcher.group(1);
        }
        
        return null;
    }
}

