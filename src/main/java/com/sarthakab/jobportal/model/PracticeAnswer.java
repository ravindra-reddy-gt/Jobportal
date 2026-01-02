package com.sarthakab.jobportal.model;

import jakarta.persistence.*;

/**
 * Practice Answer entity - stores user's answer for each question in a practice attempt
 */
@Entity
@Table(name = "practice_answers")
public class PracticeAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "practice_attempt_id", nullable = false)
    private PracticeAttempt practiceAttempt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "practice_question_id", nullable = false)
    private PracticeQuestion question;

    @Column(length = 1)
    private String selectedOption; // A, B, C, or D (null if not answered)

    @Column(nullable = false)
    private Boolean isCorrect = false;

    public PracticeAnswer() {}

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PracticeAttempt getPracticeAttempt() {
        return practiceAttempt;
    }

    public void setPracticeAttempt(PracticeAttempt practiceAttempt) {
        this.practiceAttempt = practiceAttempt;
    }

    public PracticeQuestion getQuestion() {
        return question;
    }

    public void setQuestion(PracticeQuestion question) {
        this.question = question;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }
}

