package com.sarthakab.jobportal.service;

import com.sarthakab.jobportal.model.PracticeQuestion;
import com.sarthakab.jobportal.model.PracticeQuiz;
import com.sarthakab.jobportal.repository.PracticeAttemptRepository;
import com.sarthakab.jobportal.repository.PracticeQuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service to generate dynamic AI-based questions for practice quizzes
 * Generates 10 random questions based on user's skills
 */
@Service
public class QuizGeneratorService {

    @Autowired
    private PracticeQuestionRepository practiceQuestionRepository;

    @Autowired
    private PracticeAttemptRepository practiceAttemptRepository;

    @Autowired
    private ResumeParserService resumeParserService;

    // Question bank organized by category and topic
    private static final Map<String, Map<String, List<QuestionTemplate>>> QUESTION_BANK = new HashMap<>();

    static {
        initializeQuestionBank();
    }

    /**
     * Generate 10 random questions for a practice quiz
     * Ensures questions don't repeat from previous attempts
     */
    @Transactional
    public List<PracticeQuestion> generateQuestions(PracticeQuiz practiceQuiz, List<String> extractedSkills) {
        Map<String, List<String>> categorizedSkills = resumeParserService.categorizeSkills(extractedSkills);
        
        // If no skills extracted, use default topics
        if (extractedSkills.isEmpty()) {
            categorizedSkills = getDefaultTopics();
        }
        
        // Ensure balanced distribution: 2-3 Frontend, 2-3 Backend, 2-3 Database, 2-3 Core CS
        List<PracticeQuestion> questions = new ArrayList<>();
        
        // Frontend questions (2-3)
        int frontendCount = Math.min(3, categorizedSkills.get("Frontend").isEmpty() ? 0 : 3);
        if (frontendCount > 0) {
            questions.addAll(generateQuestionsByCategory("Frontend", categorizedSkills.get("Frontend"), frontendCount, practiceQuiz, questions.size()));
        } else {
            questions.addAll(generateQuestionsByCategory("Frontend", Arrays.asList("HTML", "CSS", "JavaScript"), 2, practiceQuiz, questions.size()));
        }
        
        // Backend questions (2-3)
        int backendCount = Math.min(3, categorizedSkills.get("Backend").isEmpty() ? 0 : 3);
        if (backendCount > 0) {
            questions.addAll(generateQuestionsByCategory("Backend", categorizedSkills.get("Backend"), backendCount, practiceQuiz, questions.size()));
        } else {
            questions.addAll(generateQuestionsByCategory("Backend", Arrays.asList("Java", "Python", "Spring Boot"), 2, practiceQuiz, questions.size()));
        }
        
        // Database questions (2-3)
        int dbCount = Math.min(3, categorizedSkills.get("Database").isEmpty() ? 0 : 3);
        if (dbCount > 0) {
            questions.addAll(generateQuestionsByCategory("Database", categorizedSkills.get("Database"), dbCount, practiceQuiz, questions.size()));
        } else {
            questions.addAll(generateQuestionsByCategory("Database", Arrays.asList("MySQL", "SQL"), 2, practiceQuiz, questions.size()));
        }
        
        // Core CS questions (2-3)
        int coreCount = Math.min(3, categorizedSkills.get("Core CS").isEmpty() ? 0 : 3);
        if (coreCount > 0) {
            questions.addAll(generateQuestionsByCategory("Core CS", categorizedSkills.get("Core CS"), coreCount, practiceQuiz, questions.size()));
        } else {
            questions.addAll(generateQuestionsByCategory("Core CS", Arrays.asList("OOPs", "DSA", "OS", "DBMS"), 2, practiceQuiz, questions.size()));
        }
        
        // If we have less than 10, fill with random questions
        while (questions.size() < 10) {
            List<String> allTopics = new ArrayList<>();
            allTopics.addAll(categorizedSkills.get("Frontend"));
            allTopics.addAll(categorizedSkills.get("Backend"));
            allTopics.addAll(categorizedSkills.get("Database"));
            allTopics.addAll(categorizedSkills.get("Core CS"));
            
            if (allTopics.isEmpty()) {
                allTopics = Arrays.asList("Java", "Python", "HTML", "CSS", "JavaScript", "MySQL", "OOPs", "DSA");
            }
            
            String randomTopic = allTopics.get(new Random().nextInt(allTopics.size()));
            String category = getCategoryForTopic(randomTopic);
            List<PracticeQuestion> additional = generateQuestionsByCategory(category, Arrays.asList(randomTopic), 1, practiceQuiz, questions.size());
            if (!additional.isEmpty()) {
                questions.addAll(additional);
            } else {
                break; // Prevent infinite loop
            }
        }
        
        // Shuffle and limit to 10
        Collections.shuffle(questions);
        return questions.stream().limit(10).collect(Collectors.toList());
    }

    /**
     * Generate questions for a specific category and topics
     */
    private List<PracticeQuestion> generateQuestionsByCategory(String category, List<String> topics, int count, PracticeQuiz practiceQuiz, int startNumber) {
        List<PracticeQuestion> questions = new ArrayList<>();
        Random random = new Random();
        
        // Get all available questions for these topics
        List<QuestionTemplate> availableQuestions = new ArrayList<>();
        for (String topic : topics) {
            String topicKey = topic.toLowerCase();
            if (QUESTION_BANK.containsKey(category)) {
                Map<String, List<QuestionTemplate>> categoryQuestions = QUESTION_BANK.get(category);
                for (Map.Entry<String, List<QuestionTemplate>> entry : categoryQuestions.entrySet()) {
                    if (entry.getKey().toLowerCase().contains(topicKey) || topicKey.contains(entry.getKey().toLowerCase())) {
                        availableQuestions.addAll(entry.getValue());
                    }
                }
            }
        }
        
        // If no specific questions found, use category defaults
        if (availableQuestions.isEmpty() && QUESTION_BANK.containsKey(category)) {
            Map<String, List<QuestionTemplate>> categoryQuestions = QUESTION_BANK.get(category);
            for (List<QuestionTemplate> questionList : categoryQuestions.values()) {
                availableQuestions.addAll(questionList);
            }
        }
        
        // Get previously used question IDs for this user to avoid repetition
        Set<Long> usedQuestionIds = getUsedQuestionIds(practiceQuiz.getUser());
        
        // Filter out already used questions
        List<QuestionTemplate> unusedQuestions = availableQuestions.stream()
            .filter(q -> !usedQuestionIds.contains(q.getId()))
            .collect(Collectors.toList());
        
        // If all questions used, reset and use all
        if (unusedQuestions.isEmpty()) {
            unusedQuestions = availableQuestions;
        }
        
        // Randomly select questions
        Collections.shuffle(unusedQuestions);
        for (int i = 0; i < Math.min(count, unusedQuestions.size()) && questions.size() < count; i++) {
            QuestionTemplate template = unusedQuestions.get(i);
            PracticeQuestion question = createQuestionFromTemplate(template, category, practiceQuiz, startNumber + questions.size() + 1);
            questions.add(question);
        }
        
        return questions;
    }

    /**
     * Get previously used question IDs for a user
     */
    private Set<Long> getUsedQuestionIds(com.sarthakab.jobportal.model.User user) {
        // Get all practice attempts for this user
        List<com.sarthakab.jobportal.model.PracticeAttempt> attempts = practiceAttemptRepository.findByUser(user);
        Set<Long> usedIds = new HashSet<>();
        
        for (com.sarthakab.jobportal.model.PracticeAttempt attempt : attempts) {
            if (attempt.getPracticeQuiz() != null && attempt.getPracticeQuiz().getQuestions() != null) {
                for (com.sarthakab.jobportal.model.PracticeQuestion q : attempt.getPracticeQuiz().getQuestions()) {
                    // Use question text hash as ID to track similar questions
                    if (q.getText() != null) {
                        usedIds.add((long) q.getText().hashCode());
                    }
                }
            }
        }
        
        return usedIds;
    }

    /**
     * Create PracticeQuestion from template
     */
    private PracticeQuestion createQuestionFromTemplate(QuestionTemplate template, String category, PracticeQuiz practiceQuiz, int questionNumber) {
        PracticeQuestion question = new PracticeQuestion();
        question.setPracticeQuiz(practiceQuiz);
        question.setText(template.text);
        question.setOptionA(template.optionA);
        question.setOptionB(template.optionB);
        question.setOptionC(template.optionC);
        question.setOptionD(template.optionD);
        question.setCorrectOption(template.correctOption);
        question.setCategory(category);
        question.setTopic(template.topic);
        question.setQuestionNumber(questionNumber);
        return question;
    }

    /**
     * Get category for a topic
     */
    private String getCategoryForTopic(String topic) {
        String lower = topic.toLowerCase();
        if (lower.contains("html") || lower.contains("css") || lower.contains("javascript") || lower.contains("react") || lower.contains("angular") || lower.contains("vue")) {
            return "Frontend";
        } else if (lower.contains("java") || lower.contains("python") || lower.contains("spring") || lower.contains("node") || lower.contains("backend")) {
            return "Backend";
        } else if (lower.contains("mysql") || lower.contains("sql") || lower.contains("database") || lower.contains("mongodb") || lower.contains("dbms")) {
            return "Database";
        } else {
            return "Core CS";
        }
    }

    /**
     * Get default topics if no skills extracted
     */
    private Map<String, List<String>> getDefaultTopics() {
        Map<String, List<String>> defaultTopics = new HashMap<>();
        defaultTopics.put("Frontend", Arrays.asList("HTML", "CSS", "JavaScript"));
        defaultTopics.put("Backend", Arrays.asList("Java", "Python", "Spring Boot"));
        defaultTopics.put("Database", Arrays.asList("MySQL", "SQL"));
        defaultTopics.put("Core CS", Arrays.asList("OOPs", "DSA", "OS", "DBMS"));
        return defaultTopics;
    }

    /**
     * Initialize question bank with comprehensive questions
     */
    private static void initializeQuestionBank() {
        // Frontend Questions
        Map<String, List<QuestionTemplate>> frontendQuestions = new HashMap<>();
        
        // HTML Questions
        frontendQuestions.put("HTML", Arrays.asList(
            new QuestionTemplate(1L, "What does HTML stand for?", 
                "HyperText Markup Language", "High-level Text Markup Language", 
                "Hyperlink and Text Markup Language", "Home Tool Markup Language", "A", "HTML"),
            new QuestionTemplate(2L, "Which HTML tag is used to create a hyperlink?", 
                "<link>", "<a>", "<href>", "<url>", "B", "HTML"),
            new QuestionTemplate(3L, "What is the correct HTML element for the largest heading?", 
                "<h6>", "<heading>", "<h1>", "<head>", "C", "HTML"),
            new QuestionTemplate(4L, "Which attribute is used to define inline styles in HTML?", 
                "style", "css", "class", "styles", "A", "HTML"),
            new QuestionTemplate(5L, "What is the purpose of the <meta> tag in HTML?", 
                "To create metadata about the HTML document", "To create a table", 
                "To create a form", "To create a link", "A", "HTML")
        ));
        
        // CSS Questions
        frontendQuestions.put("CSS", Arrays.asList(
            new QuestionTemplate(6L, "What does CSS stand for?", 
                "Computer Style Sheets", "Cascading Style Sheets", 
                "Creative Style Sheets", "Colorful Style Sheets", "B", "CSS"),
            new QuestionTemplate(7L, "Which property is used to change the background color?", 
                "bgcolor", "background-color", "color", "background", "B", "CSS"),
            new QuestionTemplate(8L, "How do you select an element with id 'demo' in CSS?", 
                "#demo", ".demo", "demo", "*demo", "A", "CSS"),
            new QuestionTemplate(9L, "Which property is used to change the font of an element?", 
                "font-family", "font-style", "font-weight", "font-type", "A", "CSS"),
            new QuestionTemplate(10L, "What is the default value of the position property?", 
                "relative", "absolute", "static", "fixed", "C", "CSS")
        ));
        
        // JavaScript Questions
        frontendQuestions.put("JavaScript", Arrays.asList(
            new QuestionTemplate(11L, "Which of the following is not a JavaScript data type?", 
                "Number", "String", "Boolean", "Float", "D", "JavaScript"),
            new QuestionTemplate(12L, "What is the correct way to declare a variable in JavaScript?", 
                "var x = 5;", "variable x = 5;", "v x = 5;", "x := 5;", "A", "JavaScript"),
            new QuestionTemplate(13L, "What is the difference between == and === in JavaScript?", 
                "== compares values, === compares values and types", 
                "=== compares values, == compares values and types", 
                "They are the same", "== is for numbers, === is for strings", "A", "JavaScript"),
            new QuestionTemplate(14L, "What is a closure in JavaScript?", 
                "A function that has access to variables in its outer scope", 
                "A way to close a browser window", 
                "A method to close a file", 
                "A type of loop", "A", "JavaScript"),
            new QuestionTemplate(15L, "Which method is used to add an element to the end of an array?", 
                "push()", "pop()", "shift()", "unshift()", "A", "JavaScript")
        ));
        
        QUESTION_BANK.put("Frontend", frontendQuestions);
        
        // Backend Questions
        Map<String, List<QuestionTemplate>> backendQuestions = new HashMap<>();
        
        // Java Questions
        backendQuestions.put("Java", Arrays.asList(
            new QuestionTemplate(16L, "What is the default value of a boolean variable in Java?", 
                "true", "false", "null", "0", "B", "Java"),
            new QuestionTemplate(17L, "Which keyword is used to inherit a class in Java?", 
                "extends", "implements", "inherits", "super", "A", "Java"),
            new QuestionTemplate(18L, "What is the size of int in Java?", 
                "16 bits", "32 bits", "64 bits", "8 bits", "B", "Java"),
            new QuestionTemplate(19L, "Which method is used to start a thread in Java?", 
                "run()", "start()", "begin()", "execute()", "B", "Java"),
            new QuestionTemplate(20L, "What is the difference between ArrayList and LinkedList?", 
                "ArrayList uses dynamic array, LinkedList uses doubly linked list", 
                "They are the same", 
                "ArrayList is faster for insertion", 
                "LinkedList uses array", "A", "Java")
        ));
        
        // Spring Boot Questions
        backendQuestions.put("Spring Boot", Arrays.asList(
            new QuestionTemplate(21L, "What is Spring Boot?", 
                "A framework for building Java applications", 
                "A database", 
                "A programming language", 
                "An IDE", "A", "Spring Boot"),
            new QuestionTemplate(22L, "What annotation is used to mark a class as a Spring Boot application?", 
                "@SpringBootApplication", "@Application", "@Boot", "@Spring", "A", "Spring Boot"),
            new QuestionTemplate(23L, "What is dependency injection in Spring?", 
                "A design pattern where objects receive dependencies from external source", 
                "A way to inject code", 
                "A database operation", 
                "A security feature", "A", "Spring Boot"),
            new QuestionTemplate(24L, "Which annotation is used for REST controllers in Spring?", 
                "@Controller", "@RestController", "@Service", "@Component", "B", "Spring Boot"),
            new QuestionTemplate(25L, "What is the default embedded server in Spring Boot?", 
                "Tomcat", "Jetty", "Undertow", "Apache", "A", "Spring Boot")
        ));
        
        // Python Questions
        backendQuestions.put("Python", Arrays.asList(
            new QuestionTemplate(26L, "What is the correct way to create a list in Python?", 
                "list = []", "list = {}", "list = ()", "list = <>", "A", "Python"),
            new QuestionTemplate(27L, "Which keyword is used for function definition in Python?", 
                "def", "function", "fun", "define", "A", "Python"),
            new QuestionTemplate(28L, "What is the output of: print(2 ** 3)?", 
                "6", "8", "9", "5", "B", "Python"),
            new QuestionTemplate(29L, "What is a dictionary in Python?", 
                "A collection of key-value pairs", 
                "A list of words", 
                "A string", 
                "A number", "A", "Python"),
            new QuestionTemplate(30L, "Which method is used to add an item to a list in Python?", 
                "add()", "append()", "insert()", "push()", "B", "Python")
        ));
        
        QUESTION_BANK.put("Backend", backendQuestions);
        
        // Database Questions
        Map<String, List<QuestionTemplate>> databaseQuestions = new HashMap<>();
        
        // MySQL/SQL Questions
        databaseQuestions.put("MySQL", Arrays.asList(
            new QuestionTemplate(31L, "What does SQL stand for?", 
                "Structured Query Language", "Simple Query Language", 
                "Standard Query Language", "Sequential Query Language", "A", "MySQL"),
            new QuestionTemplate(32L, "Which SQL statement is used to retrieve data from a database?", 
                "GET", "SELECT", "FETCH", "RETRIEVE", "B", "MySQL"),
            new QuestionTemplate(33L, "What is a primary key?", 
                "A unique identifier for a row in a table", 
                "A foreign key", 
                "A column name", 
                "A table name", "A", "MySQL"),
            new QuestionTemplate(34L, "Which SQL clause is used to filter records?", 
                "FILTER", "WHERE", "HAVING", "CONDITION", "B", "MySQL"),
            new QuestionTemplate(35L, "What is the purpose of the JOIN clause in SQL?", 
                "To combine rows from two or more tables", 
                "To create a new table", 
                "To delete data", 
                "To update data", "A", "MySQL")
        ));
        
        databaseQuestions.put("SQL", databaseQuestions.get("MySQL"));
        
        QUESTION_BANK.put("Database", databaseQuestions);
        
        // Core CS Questions
        Map<String, List<QuestionTemplate>> coreCSQuestions = new HashMap<>();
        
        // OOPs Questions
        coreCSQuestions.put("OOPs", Arrays.asList(
            new QuestionTemplate(36L, "What are the four pillars of Object-Oriented Programming?", 
                "Abstraction, Encapsulation, Inheritance, Polymorphism", 
                "Class, Object, Method, Variable", 
                "Public, Private, Protected, Static", 
                "If, Else, For, While", "A", "OOPs"),
            new QuestionTemplate(37L, "What is encapsulation?", 
                "Binding data and methods together in a class", 
                "Creating objects", 
                "Inheriting classes", 
                "Polymorphism", "A", "OOPs"),
            new QuestionTemplate(38L, "What is polymorphism?", 
                "Ability of objects to take multiple forms", 
                "Creating multiple classes", 
                "Inheriting from parent class", 
                "Hiding data", "A", "OOPs"),
            new QuestionTemplate(39L, "What is inheritance?", 
                "Mechanism where a class acquires properties from another class", 
                "Creating objects", 
                "Method overloading", 
                "Data hiding", "A", "OOPs"),
            new QuestionTemplate(40L, "What is abstraction?", 
                "Hiding implementation details and showing only essential features", 
                "Creating objects", 
                "Inheriting classes", 
                "Method overriding", "A", "OOPs")
        ));
        
        // DSA Questions
        coreCSQuestions.put("DSA", Arrays.asList(
            new QuestionTemplate(41L, "What is the time complexity of binary search?", 
                "O(n)", "O(log n)", "O(n log n)", "O(1)", "B", "DSA"),
            new QuestionTemplate(42L, "What is a stack?", 
                "LIFO data structure", "FIFO data structure", 
                "Tree structure", "Graph structure", "A", "DSA"),
            new QuestionTemplate(43L, "What is a queue?", 
                "FIFO data structure", "LIFO data structure", 
                "Tree structure", "Graph structure", "A", "DSA"),
            new QuestionTemplate(44L, "What is the time complexity of quicksort in average case?", 
                "O(n)", "O(n log n)", "O(n²)", "O(log n)", "B", "DSA"),
            new QuestionTemplate(45L, "What is a binary tree?", 
                "Tree where each node has at most two children", 
                "Tree with three children", 
                "Linear data structure", 
                "Graph structure", "A", "DSA")
        ));
        
        // OS Questions
        coreCSQuestions.put("OS", Arrays.asList(
            new QuestionTemplate(46L, "What is an operating system?", 
                "System software that manages computer hardware and software resources", 
                "Application software", 
                "Hardware component", 
                "Programming language", "A", "OS"),
            new QuestionTemplate(47L, "What is process scheduling?", 
                "Method by which OS selects processes for execution", 
                "Creating processes", 
                "Deleting processes", 
                "Storing processes", "A", "OS"),
            new QuestionTemplate(48L, "What is virtual memory?", 
                "Memory management technique that uses secondary storage", 
                "RAM", 
                "Cache memory", 
                "ROM", "A", "OS"),
            new QuestionTemplate(49L, "What is a deadlock?", 
                "Situation where processes are blocked waiting for each other", 
                "Process termination", 
                "Memory allocation", 
                "CPU scheduling", "A", "OS"),
            new QuestionTemplate(50L, "What is paging?", 
                "Memory management scheme that eliminates need for contiguous allocation", 
                "Process creation", 
                "File system", 
                "I/O operation", "A", "OS")
        ));
        
        // DBMS Questions
        coreCSQuestions.put("DBMS", Arrays.asList(
            new QuestionTemplate(51L, "What does DBMS stand for?", 
                "Database Management System", "Data Backup Management System", 
                "Database Modeling System", "Data Binding Management System", "A", "DBMS"),
            new QuestionTemplate(52L, "What is normalization?", 
                "Process of organizing data to reduce redundancy", 
                "Creating databases", 
                "Deleting data", 
                "Backing up data", "A", "DBMS"),
            new QuestionTemplate(53L, "What is ACID in database transactions?", 
                "Atomicity, Consistency, Isolation, Durability", 
                "Access, Create, Insert, Delete", 
                "Algorithm, Code, Interface, Data", 
                "Application, Client, Internet, Database", "A", "DBMS"),
            new QuestionTemplate(54L, "What is a foreign key?", 
                "Key that references primary key of another table", 
                "Primary key", 
                "Unique key", 
                "Index key", "A", "DBMS"),
            new QuestionTemplate(55L, "What is an index in a database?", 
                "Data structure that improves speed of data retrieval", 
                "Table name", 
                "Column name", 
                "Row identifier", "A", "DBMS")
        ));
        
        QUESTION_BANK.put("Core CS", coreCSQuestions);
    }

    /**
     * Question template class
     */
    private static class QuestionTemplate {
        Long id;
        String text;
        String optionA;
        String optionB;
        String optionC;
        String optionD;
        String correctOption;
        String topic;

        QuestionTemplate(Long id, String text, String optionA, String optionB, String optionC, String optionD, String correctOption, String topic) {
            this.id = id;
            this.text = text;
            this.optionA = optionA;
            this.optionB = optionB;
            this.optionC = optionC;
            this.optionD = optionD;
            this.correctOption = correctOption;
            this.topic = topic;
        }

        public Long getId() {
            return id;
        }

        public String getText() {
            return text;
        }

        public String getOptionA() {
            return optionA;
        }

        public String getOptionB() {
            return optionB;
        }

        public String getOptionC() {
            return optionC;
        }

        public String getOptionD() {
            return optionD;
        }

        public String getCorrectOption() {
            return correctOption;
        }

        public String getTopic() {
            return topic;
        }
    }
}

