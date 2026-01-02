package com.sarthakab.jobportal.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "employer_requests")
public class EmployerRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String companyName;

    private String website;

    @Column(length = 180)
    private String companyEmail;

    @Column(length = 120)
    private String companyId; // employee/company id reference

    // stored filesystem path or filename for uploaded ID card image/pdf
    private String idCardPath;
    private String idCardOriginalName;
    private String idCardContentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    private LocalDateTime createdAt = LocalDateTime.now();

    public enum Status { PENDING, APPROVED, REJECTED }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getCompanyEmail() { return companyEmail; }
    public void setCompanyEmail(String companyEmail) { this.companyEmail = companyEmail; }
    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getIdCardPath() { return idCardPath; }
    public void setIdCardPath(String idCardPath) { this.idCardPath = idCardPath; }
    public String getIdCardOriginalName() { return idCardOriginalName; }
    public void setIdCardOriginalName(String idCardOriginalName) { this.idCardOriginalName = idCardOriginalName; }
    public String getIdCardContentType() { return idCardContentType; }
    public void setIdCardContentType(String idCardContentType) { this.idCardContentType = idCardContentType; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
