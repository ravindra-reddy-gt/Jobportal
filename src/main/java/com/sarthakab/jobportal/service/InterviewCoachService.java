package com.sarthakab.jobportal.service;

import com.sarthakab.jobportal.model.InterviewQuestion;
import com.sarthakab.jobportal.model.InterviewSession;
import com.sarthakab.jobportal.model.JobPost;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.InterviewSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class InterviewCoachService {

    @Autowired
    private InterviewSessionRepository sessionRepository;

    @Autowired
    private JavaCompilerService javaCompilerService;

    // Question banks by category
    private static final Map<String, List<String>> TECHNICAL_QUESTIONS = new HashMap<>();
    private static final Map<String, List<String>> BEHAVIORAL_QUESTIONS = new HashMap<>();
    private static final Map<String, List<String>> SYSTEM_DESIGN_QUESTIONS = new HashMap<>();
    private static final Map<String, List<CodingQuestion>> CODING_QUESTIONS = new HashMap<>();

    static {
        // Java/Spring Boot Questions
        TECHNICAL_QUESTIONS.put("Java", Arrays.asList(
            "Explain the difference between ArrayList and LinkedList. When would you use each?",
            "What is the difference between == and equals() in Java?",
            "Explain the concept of multithreading in Java. How do you create a thread?",
            "What is Spring Boot? What are its main advantages?",
            "Explain dependency injection in Spring. How does it work?",
            "What is the difference between @Component, @Service, and @Repository?",
            "Explain REST API principles. What makes an API RESTful?",
            "What is the difference between GET and POST requests?",
            "How do you handle exceptions in Spring Boot?",
            "Explain the concept of transactions in Spring. What is @Transactional?"
        ));

        TECHNICAL_QUESTIONS.put("Frontend", Arrays.asList(
            "Explain the difference between let, const, and var in JavaScript.",
            "What is the Document Object Model (DOM)? How do you manipulate it?",
            "Explain the concept of closures in JavaScript.",
            "What is React? What are its main features?",
            "Explain the difference between state and props in React.",
            "What is CSS Flexbox? How does it work?",
            "Explain the concept of responsive web design.",
            "What is the difference between HTTP and HTTPS?",
            "Explain async/await in JavaScript.",
            "What is the difference between == and === in JavaScript?"
        ));

        TECHNICAL_QUESTIONS.put("Database", Arrays.asList(
            "Explain the difference between SQL and NoSQL databases.",
            "What is normalization in databases? Why is it important?",
            "Explain ACID properties in database transactions.",
            "What is the difference between INNER JOIN and LEFT JOIN?",
            "Explain indexing in databases. How does it improve performance?",
            "What is a stored procedure? When would you use it?",
            "Explain the concept of database transactions.",
            "What is the difference between DELETE and TRUNCATE?",
            "Explain database relationships: one-to-one, one-to-many, many-to-many.",
            "What is database connection pooling? Why is it important?"
        ));

        TECHNICAL_QUESTIONS.put("General", Arrays.asList(
            "Explain the difference between procedural and object-oriented programming.",
            "What is version control? How do you use Git?",
            "Explain the concept of API. What are REST APIs?",
            "What is the difference between authentication and authorization?",
            "Explain the concept of microservices architecture.",
            "What is CI/CD? How does it work?",
            "Explain the concept of design patterns. Name a few common ones.",
            "What is the difference between compiled and interpreted languages?",
            "Explain the concept of data structures. What are arrays, lists, and maps?",
            "What is the difference between stack and heap memory?"
        ));

        // Behavioral Questions
        BEHAVIORAL_QUESTIONS.put("General", Arrays.asList(
            "Tell me about yourself.",
            "Why do you want to work for this company?",
            "What are your strengths and weaknesses?",
            "Describe a challenging project you worked on. How did you handle it?",
            "Tell me about a time when you had to work under pressure.",
            "Describe a situation where you had to work in a team. What was your role?",
            "How do you handle conflicts in the workplace?",
            "Tell me about a time when you made a mistake. How did you handle it?",
            "Where do you see yourself in 5 years?",
            "Why are you leaving your current job?",
            "How do you prioritize your work when you have multiple deadlines?",
            "Describe a time when you had to learn a new technology quickly."
        ));

        // System Design Questions
        SYSTEM_DESIGN_QUESTIONS.put("General", Arrays.asList(
            "Design a URL shortening service like bit.ly.",
            "How would you design a chat application like WhatsApp?",
            "Design a recommendation system for an e-commerce platform.",
            "How would you design a distributed file storage system?",
            "Design a system to handle millions of concurrent users.",
            "How would you design a search engine?",
            "Design a notification system for a social media platform.",
            "How would you design a rate limiting system?",
            "Design a system for real-time analytics.",
            "How would you design a distributed cache system?"
        ));

        // Coding Questions
        CODING_QUESTIONS.put("Java", Arrays.asList(
            new CodingQuestion(
                "Write a Java method to reverse a string. The method should take a String as input and return the reversed string.",
                "public class Solution {\n    public static void main(String[] args) {\n        // Test your method here\n        System.out.println(reverseString(\"hello\"));\n        System.out.println(reverseString(\"Java\"));\n    }\n    \n    public static String reverseString(String str) {\n        // Your code here\n        return \"\";\n    }\n}",
                "hello\nJava",
                "olleh\navaJ"
            ),
            new CodingQuestion(
                "Write a Java method to find the maximum element in an array of integers.",
                "public class Solution {\n    public static void main(String[] args) {\n        // Test your method here\n        int[] arr1 = {3, 7, 2, 9, 1};\n        int[] arr2 = {-5, -2, -10};\n        System.out.println(findMax(arr1));\n        System.out.println(findMax(arr2));\n    }\n    \n    public static int findMax(int[] arr) {\n        // Your code here\n        return 0;\n    }\n}",
                "3 7 2 9 1\n-5 -2 -10",
                "9\n-2"
            ),
            new CodingQuestion(
                "Write a Java method to check if a number is prime. Return true if prime, false otherwise.",
                "public class Solution {\n    public static void main(String[] args) {\n        // Test your method here\n        System.out.println(isPrime(7));\n        System.out.println(isPrime(10));\n    }\n    \n    public static boolean isPrime(int n) {\n        // Your code here\n        return false;\n    }\n}",
                "7\n10",
                "true\nfalse"
            ),
            new CodingQuestion(
                "Write a Java method to calculate the factorial of a number.",
                "public class Solution {\n    public static void main(String[] args) {\n        // Test your method here\n        System.out.println(factorial(5));\n        System.out.println(factorial(0));\n    }\n    \n    public static long factorial(int n) {\n        // Your code here\n        return 0;\n    }\n}",
                "5\n0",
                "120\n1"
            ),
            new CodingQuestion(
                "Write a Java method to find the sum of all elements in an array.",
                "public class Solution {\n    public static void main(String[] args) {\n        // Test your method here\n        int[] arr1 = {1, 2, 3, 4, 5};\n        int[] arr2 = {10, 20, 30};\n        System.out.println(sumArray(arr1));\n        System.out.println(sumArray(arr2));\n    }\n    \n    public static int sumArray(int[] arr) {\n        // Your code here\n        return 0;\n    }\n}",
                "1 2 3 4 5\n10 20 30",
                "15\n60"
            )
        ));
    }

    /**
     * Inner class for coding questions
     */
    public static class CodingQuestion {
        private String question;
        private String template;
        private String testCases;
        private String expectedOutput;

        public CodingQuestion(String question, String template, String testCases, String expectedOutput) {
            this.question = question;
            this.template = template;
            this.testCases = testCases;
            this.expectedOutput = expectedOutput;
        }

        public String getQuestion() { return question; }
        public String getTemplate() { return template; }
        public String getTestCases() { return testCases; }
        public String getExpectedOutput() { return expectedOutput; }
    }

    /**
     * Generate interview questions based on job post or category
     */
    public List<InterviewQuestion> generateQuestions(InterviewSession session, JobPost jobPost, String category) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        // Determine question types based on job
        String jobProfile = jobPost != null ? jobPost.getPostProfile().toLowerCase() : "";
        List<String> techStack = jobPost != null ? jobPost.getPostTechStack() : new ArrayList<>();
        
        // Determine category
        String questionCategory = determineCategory(jobProfile, techStack, category);
        session.setCategory(questionCategory);
        
        // Generate 6-8 questions (mix of technical, behavioral, coding, and system design)
        int totalQuestions = 7;
        session.setTotalQuestions(totalQuestions);
        
        // Technical questions (2-3)
        List<String> technicalQ = getTechnicalQuestions(questionCategory, techStack);
        for (int i = 0; i < Math.min(3, technicalQ.size()); i++) {
            InterviewQuestion q = new InterviewQuestion();
            q.setSession(session);
            q.setQuestion(technicalQ.get(i));
            q.setQuestionType("TECHNICAL");
            q.setQuestionNumber(questions.size() + 1);
            questions.add(q);
        }
        
        // Coding questions (1-2) - ALWAYS add at least one coding question
        // This ensures coding questions are always included regardless of category
        List<CodingQuestion> codingQ = CODING_QUESTIONS.get("Java");
        if (codingQ != null && !codingQ.isEmpty()) {
            Collections.shuffle(codingQ);
            CodingQuestion cq = codingQ.get(0);
            InterviewQuestion q = new InterviewQuestion();
            q.setSession(session);
            q.setQuestion(cq.getQuestion());
            q.setQuestionType("CODING");
            q.setQuestionNumber(questions.size() + 1);
            q.setTestCases(cq.getTestCases());
            q.setExpectedOutput(cq.getExpectedOutput());
            // Set template as initial code
            q.setUserCode(cq.getTemplate());
            questions.add(q);
            System.out.println("[InterviewCoachService] Added coding question: " + cq.getQuestion());
            
            // Optionally add a second coding question if we have space
            if (questions.size() < totalQuestions && codingQ.size() > 1) {
                CodingQuestion cq2 = codingQ.get(1);
                InterviewQuestion q2 = new InterviewQuestion();
                q2.setSession(session);
                q2.setQuestion(cq2.getQuestion());
                q2.setQuestionType("CODING");
                q2.setQuestionNumber(questions.size() + 1);
                q2.setTestCases(cq2.getTestCases());
                q2.setExpectedOutput(cq2.getExpectedOutput());
                q2.setUserCode(cq2.getTemplate());
                questions.add(q2);
                System.out.println("[InterviewCoachService] Added second coding question: " + cq2.getQuestion());
            }
        } else {
            System.out.println("[InterviewCoachService] ERROR: No coding questions available!");
        }
        
        // Behavioral questions (1-2)
        List<String> behavioralQ = BEHAVIORAL_QUESTIONS.get("General");
        Collections.shuffle(behavioralQ);
        for (int i = 0; i < Math.min(2, behavioralQ.size()); i++) {
            InterviewQuestion q = new InterviewQuestion();
            q.setSession(session);
            q.setQuestion(behavioralQ.get(i));
            q.setQuestionType("BEHAVIORAL");
            q.setQuestionNumber(questions.size() + 1);
            questions.add(q);
        }
        
        // System design (if senior role, 1 question)
        if (jobPost != null && jobPost.getReqExperience() != null && jobPost.getReqExperience() >= 3) {
            List<String> systemDesignQ = SYSTEM_DESIGN_QUESTIONS.get("General");
            Collections.shuffle(systemDesignQ);
            if (!systemDesignQ.isEmpty()) {
                InterviewQuestion q = new InterviewQuestion();
                q.setSession(session);
                q.setQuestion(systemDesignQ.get(0));
                q.setQuestionType("SYSTEM_DESIGN");
                q.setQuestionNumber(questions.size() + 1);
                questions.add(q);
            }
        }
        
        // Limit to totalQuestions
        if (questions.size() > totalQuestions) {
            questions = questions.subList(0, totalQuestions);
        }
        
        return questions;
    }

    /**
     * Generate ONLY coding questions for a coding-only interview session
     */
    public List<InterviewQuestion> generateCodingOnlyQuestions(InterviewSession session, int numberOfQuestions) {
        List<InterviewQuestion> questions = new ArrayList<>();
        
        List<CodingQuestion> codingQ = CODING_QUESTIONS.get("Java");
        if (codingQ == null || codingQ.isEmpty()) {
            System.out.println("[InterviewCoachService] ERROR: No coding questions available!");
            return questions;
        }
        
        // Shuffle and take the requested number of questions
        Collections.shuffle(codingQ);
        int questionsToAdd = Math.min(numberOfQuestions, codingQ.size());
        
        for (int i = 0; i < questionsToAdd; i++) {
            CodingQuestion cq = codingQ.get(i);
            InterviewQuestion q = new InterviewQuestion();
            q.setSession(session);
            q.setQuestion(cq.getQuestion());
            q.setQuestionType("CODING");
            q.setQuestionNumber(i + 1);
            q.setTestCases(cq.getTestCases());
            q.setExpectedOutput(cq.getExpectedOutput());
            // Set template as initial code (score is null, so it's considered unanswered)
            q.setUserCode(cq.getTemplate());
            q.setScore(null); // Explicitly set score to null to mark as unanswered
            questions.add(q);
            System.out.println("[InterviewCoachService] Added coding question " + (i + 1) + ": " + cq.getQuestion() + 
                             " (Score: null, UserCode: " + (q.getUserCode() != null ? "present" : "null") + ")");
        }
        
        session.setTotalQuestions(questions.size());
        session.setCategory("Coding Only");
        
        return questions;
    }

    private String determineCategory(String jobProfile, List<String> techStack, String providedCategory) {
        if (providedCategory != null && !providedCategory.trim().isEmpty()) {
            System.out.println("[InterviewCoachService] Using provided category: " + providedCategory);
            return providedCategory;
        }
        
        if (jobProfile != null && (jobProfile.toLowerCase().contains("java") || jobProfile.toLowerCase().contains("spring"))) {
            System.out.println("[InterviewCoachService] Detected Java category from job profile: " + jobProfile);
            return "Java";
        }
        
        if (techStack != null && techStack.stream().anyMatch(t -> t.toLowerCase().contains("java") || t.toLowerCase().contains("spring"))) {
            System.out.println("[InterviewCoachService] Detected Java category from tech stack: " + techStack);
            return "Java";
        }
        
        if (jobProfile != null && (jobProfile.toLowerCase().contains("frontend") || jobProfile.toLowerCase().contains("react") || jobProfile.toLowerCase().contains("javascript"))) {
            return "Frontend";
        }
        
        if (techStack != null && techStack.stream().anyMatch(t -> t.toLowerCase().contains("react") || t.toLowerCase().contains("javascript"))) {
            return "Frontend";
        }
        
        if (jobProfile != null && (jobProfile.toLowerCase().contains("database") || jobProfile.toLowerCase().contains("sql"))) {
            return "Database";
        }
        
        if (techStack != null && techStack.stream().anyMatch(t -> t.toLowerCase().contains("mysql") || t.toLowerCase().contains("database"))) {
            return "Database";
        }
        
        System.out.println("[InterviewCoachService] Defaulting to General category");
        return "General";
    }

    private List<String> getTechnicalQuestions(String category, List<String> techStack) {
        List<String> questions = new ArrayList<>();
        
        // Get questions for the category
        if (TECHNICAL_QUESTIONS.containsKey(category)) {
            questions.addAll(TECHNICAL_QUESTIONS.get(category));
        }
        
        // Add general questions if needed
        if (questions.size() < 4) {
            questions.addAll(TECHNICAL_QUESTIONS.get("General"));
        }
        
        // Shuffle and return
        Collections.shuffle(questions);
        return questions;
    }

    /**
     * Evaluate answer and provide feedback
     */
    public void evaluateAnswer(InterviewQuestion question) {
        String questionType = question.getQuestionType();
        
        // Handle coding questions differently
        if ("CODING".equals(questionType)) {
            evaluateCode(question);
            return;
        }
        
        String answer = question.getUserAnswer();
        String questionText = question.getQuestion();
        
        if (answer == null || answer.trim().isEmpty()) {
            question.setScore(0.0);
            question.setFeedback("No answer provided. Please provide a detailed answer to demonstrate your knowledge.");
            return;
        }
        
        // Simple rule-based evaluation (can be enhanced with AI/ML)
        double score = evaluateAnswerQuality(answer, questionType);
        String feedback = generateFeedback(answer, questionText, questionType, score);
        
        question.setScore(score);
        question.setFeedback(feedback);
    }

    /**
     * Evaluate code submission
     */
    private void evaluateCode(InterviewQuestion question) {
        String code = question.getUserCode();
        
        if (code == null || code.trim().isEmpty()) {
            question.setScore(0.0);
            question.setFeedback("No code provided. Please write and submit your solution.");
            return;
        }

        // Compile and run the code
        JavaCompilerService.CompilationResult result = javaCompilerService.compileAndRun(code, question.getTestCases());
        
        question.setCompilationOutput(result.getCompilationOutput());
        question.setExecutionOutput(result.getOutput());
        
        if (!result.isSuccess()) {
            question.setScore(0.0);
            question.setFeedback("Compilation or execution error:\n" + result.getError());
            return;
        }

        // Compare output with expected output
        String actualOutput = result.getOutput() != null ? result.getOutput().trim() : "";
        String expectedOutput = question.getExpectedOutput() != null ? question.getExpectedOutput().trim() : "";
        
        double score = 0.0;
        String feedback = "";
        
        if (actualOutput.equals(expectedOutput)) {
            score = 100.0;
            feedback = "Excellent! Your code passed all test cases. The output matches the expected result perfectly.";
        } else {
            // Partial credit based on similarity
            score = calculateCodeScore(actualOutput, expectedOutput);
            
            feedback = "Your code compiled and ran, but the output doesn't match the expected result.\n\n";
            feedback += "Expected Output:\n" + expectedOutput + "\n\n";
            feedback += "Your Output:\n" + actualOutput + "\n\n";
            feedback += "Please review your logic and try again.";
        }
        
        question.setScore(score);
        question.setFeedback(feedback);
    }

    /**
     * Calculate score based on output similarity
     */
    private double calculateCodeScore(String actual, String expected) {
        if (actual == null || expected == null) {
            return 0.0;
        }
        
        // Simple similarity check
        String[] actualLines = actual.split("\n");
        String[] expectedLines = expected.split("\n");
        
        int matches = 0;
        int total = Math.max(actualLines.length, expectedLines.length);
        
        for (int i = 0; i < Math.min(actualLines.length, expectedLines.length); i++) {
            if (actualLines[i].trim().equals(expectedLines[i].trim())) {
                matches++;
            }
        }
        
        if (total == 0) {
            return 0.0;
        }
        
        // Base score for compilation success
        double baseScore = 30.0;
        // Additional score for matching outputs
        double matchScore = (matches / (double) total) * 70.0;
        
        return Math.min(100.0, baseScore + matchScore);
    }

    private double evaluateAnswerQuality(String answer, String questionType) {
        double score = 50.0; // Base score
        
        // Length check
        int wordCount = answer.trim().split("\\s+").length;
        if (wordCount < 20) {
            score -= 20; // Too short
        } else if (wordCount > 100) {
            score += 10; // Detailed answer
        }
        
        // Technical keywords check
        if (questionType.equals("TECHNICAL")) {
            String lowerAnswer = answer.toLowerCase();
            if (lowerAnswer.contains("example") || lowerAnswer.contains("for instance")) {
                score += 10; // Provides examples
            }
            if (lowerAnswer.contains("because") || lowerAnswer.contains("reason")) {
                score += 10; // Explains reasoning
            }
            if (lowerAnswer.contains("difference") || lowerAnswer.contains("compare")) {
                score += 5; // Makes comparisons
            }
        }
        
        // Behavioral keywords
        if (questionType.equals("BEHAVIORAL")) {
            String lowerAnswer = answer.toLowerCase();
            if (lowerAnswer.contains("i") && lowerAnswer.contains("team")) {
                score += 10; // Mentions teamwork
            }
            if (lowerAnswer.contains("learn") || lowerAnswer.contains("improve")) {
                score += 10; // Shows learning mindset
            }
            if (lowerAnswer.contains("challenge") || lowerAnswer.contains("problem")) {
                score += 5; // Discusses challenges
            }
        }
        
        // System design keywords
        if (questionType.equals("SYSTEM_DESIGN")) {
            String lowerAnswer = answer.toLowerCase();
            if (lowerAnswer.contains("scalable") || lowerAnswer.contains("scale")) {
                score += 10;
            }
            if (lowerAnswer.contains("database") || lowerAnswer.contains("cache")) {
                score += 10;
            }
            if (lowerAnswer.contains("load balancer") || lowerAnswer.contains("distributed")) {
                score += 10;
            }
        }
        
        // Cap at 100
        return Math.min(100.0, Math.max(0.0, score));
    }

    private String generateFeedback(String answer, String question, String questionType, double score) {
        StringBuilder feedback = new StringBuilder();
        
        if (score >= 80) {
            feedback.append("Excellent answer! ");
        } else if (score >= 60) {
            feedback.append("Good answer. ");
        } else if (score >= 40) {
            feedback.append("Your answer needs improvement. ");
        } else {
            feedback.append("Your answer is too brief or unclear. ");
        }
        
        // Specific feedback based on question type
        if (questionType.equals("TECHNICAL")) {
            feedback.append("For technical questions, try to:\n");
            feedback.append("- Explain the concept clearly\n");
            feedback.append("- Provide examples or use cases\n");
            feedback.append("- Mention best practices if applicable\n");
            feedback.append("- Compare with alternatives if relevant");
        } else if (questionType.equals("BEHAVIORAL")) {
            feedback.append("For behavioral questions, use the STAR method:\n");
            feedback.append("- Situation: Set the context\n");
            feedback.append("- Task: Describe your responsibility\n");
            feedback.append("- Action: Explain what you did\n");
            feedback.append("- Result: Share the outcome");
        } else if (questionType.equals("SYSTEM_DESIGN")) {
            feedback.append("For system design questions, consider:\n");
            feedback.append("- Scalability and performance\n");
            feedback.append("- Database design and caching\n");
            feedback.append("- Load balancing and distribution\n");
            feedback.append("- Security and reliability");
        }
        
        // Additional tips
        if (answer.trim().split("\\s+").length < 30) {
            feedback.append("\n\nTip: Try to provide more detailed answers with examples.");
        }
        
        return feedback.toString();
    }

    /**
     * Complete session and calculate overall feedback
     */
    @Transactional
    public void completeSession(InterviewSession session) {
        List<InterviewQuestion> questions = session.getQuestions();
        
        if (questions.isEmpty()) {
            return;
        }
        
        // Calculate average score
        double totalScore = questions.stream()
            .filter(q -> q.getScore() != null)
            .mapToDouble(InterviewQuestion::getScore)
            .average()
            .orElse(0.0);
        
        session.setAverageScore(totalScore);
        session.setAnsweredQuestions(questions.size());
        session.setStatus("COMPLETED");
        session.setCompletedAt(java.time.LocalDateTime.now());
        
        // Generate overall feedback
        String overallFeedback = generateOverallFeedback(session, totalScore);
        session.setOverallFeedback(overallFeedback);
        
        sessionRepository.save(session);
        
        // Trigger notifications for test completion
        // This will be handled by InterviewCoachController after session completion
        // to have access to NotificationService
    }

    private String generateOverallFeedback(InterviewSession session, double averageScore) {
        StringBuilder feedback = new StringBuilder();
        
        if (averageScore >= 80) {
            feedback.append("Outstanding performance! You demonstrated strong knowledge and communication skills. ");
        } else if (averageScore >= 60) {
            feedback.append("Good performance overall. You have a solid foundation with room for improvement. ");
        } else if (averageScore >= 40) {
            feedback.append("Your performance needs improvement. Focus on providing more detailed answers. ");
        } else {
            feedback.append("Your performance was below expectations. Consider practicing more and studying the fundamentals. ");
        }
        
        feedback.append("\n\nKey Strengths:\n");
        List<InterviewQuestion> questions = session.getQuestions();
        long technicalCount = questions.stream().filter(q -> "TECHNICAL".equals(q.getQuestionType())).count();
        long behavioralCount = questions.stream().filter(q -> "BEHAVIORAL".equals(q.getQuestionType())).count();
        
        if (technicalCount > 0) {
            double techAvg = questions.stream()
                .filter(q -> "TECHNICAL".equals(q.getQuestionType()) && q.getScore() != null)
                .mapToDouble(InterviewQuestion::getScore)
                .average()
                .orElse(0.0);
            feedback.append("- Technical Questions: ").append(String.format("%.1f", techAvg)).append("/100\n");
        }
        
        if (behavioralCount > 0) {
            double behavioralAvg = questions.stream()
                .filter(q -> "BEHAVIORAL".equals(q.getQuestionType()) && q.getScore() != null)
                .mapToDouble(InterviewQuestion::getScore)
                .average()
                .orElse(0.0);
            feedback.append("- Behavioral Questions: ").append(String.format("%.1f", behavioralAvg)).append("/100\n");
        }
        
        feedback.append("\nRecommendations:\n");
        if (averageScore < 70) {
            feedback.append("- Practice more interview questions\n");
            feedback.append("- Study the fundamentals of your field\n");
            feedback.append("- Work on clear communication\n");
        }
        feedback.append("- Review your answers and identify areas for improvement\n");
        feedback.append("- Practice explaining technical concepts clearly\n");
        
        return feedback.toString();
    }
}

