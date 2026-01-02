package com.sarthakab.jobportal.service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sarthakab.jobportal.model.*;
import com.sarthakab.jobportal.model.CareerRecommendation.RecommendationType;
import com.sarthakab.jobportal.repository.*;

@Service
public class AIRecommendationService {

    private final CareerRecommendationRepository recommendationRepo;
    private final QuizAttemptRepository quizAttemptRepo;
    private final ApplicationRepository applicationRepo;
    private final JobRepo jobRepo;
    private final UserRepository userRepo;

    @Autowired
    public AIRecommendationService(
            CareerRecommendationRepository recommendationRepo,
            QuizAttemptRepository quizAttemptRepo,
            ApplicationRepository applicationRepo,
            JobRepo jobRepo,
            UserRepository userRepo) {
        this.recommendationRepo = recommendationRepo;
        this.quizAttemptRepo = quizAttemptRepo;
        this.applicationRepo = applicationRepo;
        this.jobRepo = jobRepo;
        this.userRepo = userRepo;
    }

    /**
     * Generate AI-powered career recommendations for a user
     */
    @Transactional
    public List<CareerRecommendation> generateRecommendations(User user) {
        List<CareerRecommendation> recommendations = new ArrayList<>();

        // Analyze user data
        UserProfileAnalysis analysis = analyzeUserProfile(user);

        // Generate job role recommendations
        recommendations.addAll(generateJobRoleRecommendations(user, analysis));

        // Generate skill recommendations
        recommendations.addAll(generateSkillRecommendations(user, analysis));

        // Generate career path recommendations
        recommendations.addAll(generateCareerPathRecommendations(user, analysis));

        // Save all recommendations
        recommendationRepo.saveAll(recommendations);

        return recommendations;
    }

    /**
     * Analyze user profile based on quiz results and applications
     */
    private UserProfileAnalysis analyzeUserProfile(User user) {
        UserProfileAnalysis analysis = new UserProfileAnalysis();

        // Analyze quiz attempts
        List<QuizAttempt> quizAttempts = quizAttemptRepo.findByUser(user);
        if (!quizAttempts.isEmpty()) {
            double avgScore = quizAttempts.stream()
                    .mapToInt(QuizAttempt::getScore)
                    .average()
                    .orElse(0.0);
            analysis.setAverageQuizScore(avgScore);
            analysis.setQuizCount(quizAttempts.size());
            
            // Extract skills from quiz feedback
            Set<String> skillsFromQuizzes = new HashSet<>();
            quizAttempts.forEach(attempt -> {
                if (attempt.getTips() != null) {
                    extractSkillsFromText(attempt.getTips(), skillsFromQuizzes);
                }
            });
            analysis.setDetectedSkills(skillsFromQuizzes);
        }

        // Analyze job applications
        List<Application> applications = applicationRepo.findByUser(user);
        if (!applications.isEmpty()) {
            analysis.setApplicationCount(applications.size());
            
            // Get applied job details
            Set<String> appliedJobProfiles = new HashSet<>();
            Set<String> appliedJobTechStacks = new HashSet<>();
            
            applications.forEach(app -> {
                jobRepo.findById(app.getJobPostId()).ifPresent(job -> {
                    if (job.getPostProfile() != null) {
                        appliedJobProfiles.add(job.getPostProfile().toLowerCase());
                    }
                    if (job.getPostTechStack() != null) {
                        appliedJobTechStacks.addAll(
                            job.getPostTechStack().stream()
                                .map(String::toLowerCase)
                                .collect(Collectors.toSet())
                        );
                    }
                });
            });
            
            analysis.setAppliedJobProfiles(appliedJobProfiles);
            analysis.setAppliedTechStacks(appliedJobTechStacks);
        }

        // Determine user's experience level
        analysis.setExperienceLevel(determineExperienceLevel(analysis));

        return analysis;
    }

    /**
     * Generate job role recommendations
     */
    private List<CareerRecommendation> generateJobRoleRecommendations(User user, UserProfileAnalysis analysis) {
        List<CareerRecommendation> recommendations = new ArrayList<>();
        
        // Get all available jobs
        List<JobPost> allJobs = jobRepo.findAll();
        
        // Score and rank jobs based on user profile
        Map<JobPost, Double> jobScores = new HashMap<>();
        
        for (JobPost job : allJobs) {
            double score = calculateJobMatchScore(job, analysis);
            if (score > 0.3) { // Only recommend if match score > 30%
                jobScores.put(job, score);
            }
        }
        
        // Get top 5 job recommendations
        jobScores.entrySet().stream()
            .sorted(Map.Entry.<JobPost, Double>comparingByValue().reversed())
            .limit(5)
            .forEach(entry -> {
                JobPost job = entry.getKey();
                Double score = entry.getValue();
                
                CareerRecommendation rec = new CareerRecommendation();
                rec.setUser(user);
                rec.setType(RecommendationType.JOB_ROLE);
                rec.setTitle(job.getPostProfile());
                rec.setDescription("Based on your profile and quiz results, this role matches your skills.");
                rec.setCategory("Job Opportunity");
                rec.setConfidenceScore(score);
                rec.setPriority(calculatePriority(score));
                rec.setReasoning(generateJobReasoning(job, analysis, score));
                rec.setSkills(job.getPostTechStack() != null ? 
                    String.join(", ", job.getPostTechStack()) : "");
                rec.setCreatedAt(LocalDateTime.now());
                rec.setExpiresAt(LocalDateTime.now().plusDays(30));
                
                recommendations.add(rec);
            });
        
        return recommendations;
    }

    /**
     * Generate skill recommendations
     */
    private List<CareerRecommendation> generateSkillRecommendations(User user, UserProfileAnalysis analysis) {
        List<CareerRecommendation> recommendations = new ArrayList<>();
        
        // Popular tech skills to recommend
        Map<String, Double> skillScores = new HashMap<>();
        
        // Skills based on applied jobs
        if (!analysis.getAppliedTechStacks().isEmpty()) {
            for (String tech : analysis.getAppliedTechStacks()) {
                skillScores.put(tech, 0.8);
            }
        }
        
        // Recommended skills based on user's current skills
        Set<String> recommendedSkills = getRecommendedSkills(analysis);
        for (String skill : recommendedSkills) {
            if (!skillScores.containsKey(skill)) {
                skillScores.put(skill, 0.6);
            }
        }
        
        // Create skill recommendations
        skillScores.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .limit(5)
            .forEach(entry -> {
                String skill = entry.getKey();
                Double score = entry.getValue();
                
                CareerRecommendation rec = new CareerRecommendation();
                rec.setUser(user);
                rec.setType(RecommendationType.SKILL);
                rec.setTitle("Learn " + skill);
                rec.setDescription("This skill is in high demand and aligns with your career goals.");
                rec.setCategory("Skill Development");
                rec.setConfidenceScore(score);
                rec.setPriority(calculatePriority(score));
                rec.setReasoning("Based on your quiz performance and job applications, learning " + skill + " would enhance your profile.");
                rec.setSkills(skill);
                rec.setCreatedAt(LocalDateTime.now());
                rec.setExpiresAt(LocalDateTime.now().plusDays(30));
                
                recommendations.add(rec);
            });
        
        return recommendations;
    }

    /**
     * Generate career path recommendations
     */
    private List<CareerRecommendation> generateCareerPathRecommendations(User user, UserProfileAnalysis analysis) {
        List<CareerRecommendation> recommendations = new ArrayList<>();
        
        // Determine career path based on analysis
        String careerPath = determineCareerPath(analysis);
        
        if (careerPath != null) {
            CareerRecommendation rec = new CareerRecommendation();
            rec.setUser(user);
            rec.setType(RecommendationType.CAREER_PATH);
            rec.setTitle(careerPath + " Career Path");
            rec.setDescription("Based on your profile, quiz results, and applications, this career path aligns with your skills and interests.");
            rec.setCategory("Career Development");
            rec.setConfidenceScore(0.75);
            rec.setPriority(8);
            rec.setReasoning(generateCareerPathReasoning(analysis, careerPath));
            rec.setSkills(getCareerPathSkills(careerPath));
            rec.setCreatedAt(LocalDateTime.now());
            rec.setExpiresAt(LocalDateTime.now().plusDays(30));
            
            recommendations.add(rec);
        }
        
        return recommendations;
    }

    // Helper methods

    private double calculateJobMatchScore(JobPost job, UserProfileAnalysis analysis) {
        double score = 0.0;
        
        // Match based on applied tech stacks
        if (job.getPostTechStack() != null && !analysis.getAppliedTechStacks().isEmpty()) {
            long matchingTechs = job.getPostTechStack().stream()
                .map(String::toLowerCase)
                .filter(analysis.getAppliedTechStacks()::contains)
                .count();
            score += (matchingTechs / (double) job.getPostTechStack().size()) * 0.4;
        }
        
        // Match based on quiz performance
        if (analysis.getAverageQuizScore() > 70) {
            score += 0.3;
        } else if (analysis.getAverageQuizScore() > 50) {
            score += 0.2;
        }
        
        // Match based on experience level
        if (job.getReqExperience() != null && analysis.getExperienceLevel() != null) {
            int userExp = analysis.getExperienceLevel();
            int jobExp = job.getReqExperience();
            if (userExp >= jobExp) {
                score += 0.3;
            } else if (userExp >= jobExp - 2) {
                score += 0.2;
            }
        }
        
        return Math.min(score, 1.0);
    }

    private int calculatePriority(double confidenceScore) {
        if (confidenceScore >= 0.8) return 10;
        if (confidenceScore >= 0.6) return 8;
        if (confidenceScore >= 0.4) return 6;
        return 4;
    }

    private String generateJobReasoning(JobPost job, UserProfileAnalysis analysis, double score) {
        StringBuilder reasoning = new StringBuilder();
        reasoning.append("Match score: ").append(String.format("%.0f%%", score * 100)).append(". ");
        
        if (analysis.getAverageQuizScore() > 70) {
            reasoning.append("Your strong quiz performance (avg: ").append(String.format("%.0f", analysis.getAverageQuizScore()))
                    .append("%) indicates readiness. ");
        }
        
        if (!analysis.getAppliedTechStacks().isEmpty() && job.getPostTechStack() != null) {
            long matching = job.getPostTechStack().stream()
                .map(String::toLowerCase)
                .filter(analysis.getAppliedTechStacks()::contains)
                .count();
            if (matching > 0) {
                reasoning.append("You've applied to jobs requiring similar technologies. ");
            }
        }
        
        return reasoning.toString();
    }

    private Set<String> getRecommendedSkills(UserProfileAnalysis analysis) {
        Set<String> skills = new HashSet<>();
        
        // Popular skills based on user's current profile
        if (analysis.getAppliedTechStacks().contains("java")) {
            skills.add("Spring Boot");
            skills.add("Microservices");
        }
        if (analysis.getAppliedTechStacks().contains("python")) {
            skills.add("Django");
            skills.add("Data Science");
        }
        if (analysis.getAppliedTechStacks().contains("javascript")) {
            skills.add("React");
            skills.add("Node.js");
        }
        
        // Always recommend some general skills
        skills.add("Git");
        skills.add("Docker");
        skills.add("AWS");
        
        return skills;
    }

    private String determineCareerPath(UserProfileAnalysis analysis) {
        if (analysis.getAppliedTechStacks().isEmpty()) {
            return "Full Stack Developer";
        }
        
        // Determine based on most applied tech stack
        Map<String, Long> techCount = analysis.getAppliedTechStacks().stream()
            .collect(Collectors.groupingBy(s -> s, Collectors.counting()));
        
        String dominantTech = techCount.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("Full Stack Developer");
        
        if (dominantTech.contains("java") || dominantTech.contains("spring")) {
            return "Backend Developer";
        } else if (dominantTech.contains("react") || dominantTech.contains("angular") || dominantTech.contains("vue")) {
            return "Frontend Developer";
        } else if (dominantTech.contains("python") || dominantTech.contains("data")) {
            return "Data Scientist";
        } else if (dominantTech.contains("devops") || dominantTech.contains("docker") || dominantTech.contains("kubernetes")) {
            return "DevOps Engineer";
        }
        
        return "Full Stack Developer";
    }

    private String generateCareerPathReasoning(UserProfileAnalysis analysis, String careerPath) {
        StringBuilder reasoning = new StringBuilder();
        reasoning.append("Based on your profile: ");
        
        if (analysis.getQuizCount() > 0) {
            reasoning.append("You've completed ").append(analysis.getQuizCount()).append(" quiz(es) with an average score of ")
                    .append(String.format("%.0f%%", analysis.getAverageQuizScore())).append(". ");
        }
        
        if (analysis.getApplicationCount() > 0) {
            reasoning.append("You've applied to ").append(analysis.getApplicationCount()).append(" job(s). ");
        }
        
        if (!analysis.getAppliedTechStacks().isEmpty()) {
            reasoning.append("Your interest in technologies like ").append(String.join(", ", analysis.getAppliedTechStacks())).append(" ");
            reasoning.append("aligns with the ").append(careerPath).append(" career path.");
        }
        
        return reasoning.toString();
    }

    private String getCareerPathSkills(String careerPath) {
        Map<String, String> pathSkills = new HashMap<>();
        pathSkills.put("Backend Developer", "Java, Spring Boot, REST APIs, Microservices, Database Design");
        pathSkills.put("Frontend Developer", "React, JavaScript, HTML/CSS, TypeScript, UI/UX");
        pathSkills.put("Data Scientist", "Python, Machine Learning, Data Analysis, SQL, Statistics");
        pathSkills.put("DevOps Engineer", "Docker, Kubernetes, CI/CD, AWS, Linux");
        pathSkills.put("Full Stack Developer", "JavaScript, Node.js, React, Database, REST APIs");
        
        return pathSkills.getOrDefault(careerPath, "General Programming, Problem Solving, Communication");
    }

    private Integer determineExperienceLevel(UserProfileAnalysis analysis) {
        // Estimate experience based on quiz scores and applications
        if (analysis.getAverageQuizScore() > 80 && analysis.getApplicationCount() > 5) {
            return 5; // Senior
        } else if (analysis.getAverageQuizScore() > 60 && analysis.getApplicationCount() > 2) {
            return 3; // Mid-level
        } else {
            return 1; // Junior
        }
    }

    private void extractSkillsFromText(String text, Set<String> skills) {
        // Simple keyword extraction
        String[] commonSkills = {"Java", "Python", "JavaScript", "React", "Spring", "SQL", "Git", "Docker"};
        String lowerText = text.toLowerCase();
        for (String skill : commonSkills) {
            if (lowerText.contains(skill.toLowerCase())) {
                skills.add(skill);
            }
        }
    }

    /**
     * Inner class to hold user profile analysis
     */
    private static class UserProfileAnalysis {
        private double averageQuizScore = 0.0;
        private int quizCount = 0;
        private int applicationCount = 0;
        private Set<String> detectedSkills = new HashSet<>();
        private Set<String> appliedJobProfiles = new HashSet<>();
        private Set<String> appliedTechStacks = new HashSet<>();
        private Integer experienceLevel = 1;

        // Getters and Setters
        public double getAverageQuizScore() { return averageQuizScore; }
        public void setAverageQuizScore(double averageQuizScore) { this.averageQuizScore = averageQuizScore; }

        public int getQuizCount() { return quizCount; }
        public void setQuizCount(int quizCount) { this.quizCount = quizCount; }

        public int getApplicationCount() { return applicationCount; }
        public void setApplicationCount(int applicationCount) { this.applicationCount = applicationCount; }

        public Set<String> getDetectedSkills() { return detectedSkills; }
        public void setDetectedSkills(Set<String> detectedSkills) { this.detectedSkills = detectedSkills; }

        public Set<String> getAppliedJobProfiles() { return appliedJobProfiles; }
        public void setAppliedJobProfiles(Set<String> appliedJobProfiles) { this.appliedJobProfiles = appliedJobProfiles; }

        public Set<String> getAppliedTechStacks() { return appliedTechStacks; }
        public void setAppliedTechStacks(Set<String> appliedTechStacks) { this.appliedTechStacks = appliedTechStacks; }

        public Integer getExperienceLevel() { return experienceLevel; }
        public void setExperienceLevel(Integer experienceLevel) { this.experienceLevel = experienceLevel; }
    }
}

