package com.sarthakab.jobportal.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "interview_questions")
public class InterviewQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private InterviewSession session;

    @Column(nullable = false, length = 500)
    private String question;

    @Column(length = 2000)
    private String userAnswer;

    @Lob
    @Column(columnDefinition = "TEXT", nullable = true)
    private String userCode; // For coding questions

    @Lob
    @Column(columnDefinition = "TEXT", nullable = true)
    private String testCases; // JSON string of test cases

    @Lob
    @Column(columnDefinition = "TEXT", nullable = true)
    private String expectedOutput; // Expected output for test cases

    @Lob
    @Column(columnDefinition = "TEXT", nullable = true)
    private String compilationOutput; // Compilation errors/output

    @Lob
    @Column(columnDefinition = "TEXT", nullable = true)
    private String executionOutput; // Program execution output

    @Column(length = 2000)
    private String feedback;

    private Double score; // Score out of 100

    @Column(length = 50)
    private String questionType; // "TECHNICAL", "BEHAVIORAL", "SYSTEM_DESIGN", "GENERAL"

    private Integer questionNumber; // Order in the interview

    private LocalDateTime askedAt;
    private LocalDateTime answeredAt;

    @PrePersist
    protected void onCreate() {
        askedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public InterviewSession getSession() { return session; }
    public void setSession(InterviewSession session) { this.session = session; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getUserAnswer() { return userAnswer; }
    public void setUserAnswer(String userAnswer) { 
        this.userAnswer = userAnswer;
        if (answeredAt == null) {
            answeredAt = LocalDateTime.now();
        }
    }

    public String getUserCode() { return userCode; }
    public void setUserCode(String userCode) { 
        this.userCode = userCode;
        if (answeredAt == null) {
            answeredAt = LocalDateTime.now();
        }
    }

    public String getTestCases() { return testCases; }
    public void setTestCases(String testCases) { this.testCases = testCases; }

    public String getExpectedOutput() { return expectedOutput; }
    public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }

    public String getCompilationOutput() { return compilationOutput; }
    public void setCompilationOutput(String compilationOutput) { this.compilationOutput = compilationOutput; }

    public String getExecutionOutput() { return executionOutput; }
    public void setExecutionOutput(String executionOutput) { this.executionOutput = executionOutput; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public Integer getQuestionNumber() { return questionNumber; }
    public void setQuestionNumber(Integer questionNumber) { this.questionNumber = questionNumber; }

    public LocalDateTime getAskedAt() { return askedAt; }
    public void setAskedAt(LocalDateTime askedAt) { this.askedAt = askedAt; }

    public LocalDateTime getAnsweredAt() { return answeredAt; }
    public void setAnsweredAt(LocalDateTime answeredAt) { this.answeredAt = answeredAt; }
}

