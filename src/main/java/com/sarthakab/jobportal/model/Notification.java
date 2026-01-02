package com.sarthakab.jobportal.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Notification entity for in-app notifications
 * Supports notifications for both HR and USER roles
 */
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private User user; // null if notification is for all users or all HRs

    @Column(nullable = false, length = 20)
    private String receiverRole; // "HR" or "USER"

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false, length = 50)
    private String iconType; // "bi-person-plus", "bi-award", "bi-briefcase", etc.

    @Column(nullable = false)
    private Boolean isRead = false;

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    // Additional fields for context
    @Column(length = 100)
    private String relatedEntityType; // "JOB", "APPLICATION", "QUIZ", "MOCK_TEST", "CODING_TEST"

    @Column
    private Long relatedEntityId; // ID of related job, application, quiz, etc.

    public Notification() {}

    public Notification(String receiverRole, String message, String iconType) {
        this.receiverRole = receiverRole;
        this.message = message;
        this.iconType = iconType;
        this.isRead = false;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getReceiverRole() {
        return receiverRole;
    }

    public void setReceiverRole(String receiverRole) {
        this.receiverRole = receiverRole;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getIconType() {
        return iconType;
    }

    public void setIconType(String iconType) {
        this.iconType = iconType;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getRelatedEntityType() {
        return relatedEntityType;
    }

    public void setRelatedEntityType(String relatedEntityType) {
        this.relatedEntityType = relatedEntityType;
    }

    public Long getRelatedEntityId() {
        return relatedEntityId;
    }

    public void setRelatedEntityId(Long relatedEntityId) {
        this.relatedEntityId = relatedEntityId;
    }
}

