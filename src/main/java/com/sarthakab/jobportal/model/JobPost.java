package com.sarthakab.jobportal.model;


import java.util.List;

import org.springframework.stereotype.Component;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

/*@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString*/
@Component
@Entity
@Table(name = "job_post")
public class JobPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "post_id", nullable = false, updatable = false)
    private Integer postId;
    private String postProfile; 
    private String postDesc;
    private Integer reqExperience;
    @ElementCollection
    @CollectionTable(name = "job_post_tech_stack", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "tech")
    private List<String> postTechStack;
    @Column(length = 180)
    private String employerEmail;
    @Column(length = 180)
    private String location;
    private Integer openings; // number of openings
    @Column(length = 100)
    private String packageAmount; // Salary package (e.g., "5-10 LPA", "₹8,00,000 - ₹12,00,000")
    
    public String getPackageAmount() {
        return packageAmount;
    }
    public void setPackageAmount(String packageAmount) {
        this.packageAmount = packageAmount;
    }
    public Integer getPostId() {
        return postId;
    }
    public void setPostId(Integer postId) {
        this.postId = postId;
    }
    public String getPostProfile() {
        return postProfile;
    }
    public void setPostProfile(String postProfile) {
        this.postProfile = postProfile;
    }
    public String getPostDesc() {
        return postDesc;
    }
    public void setPostDesc(String postDesc) {
        this.postDesc = postDesc;
    }
    public Integer getReqExperience() {
        return reqExperience;
    }
    public void setReqExperience(Integer reqExperience) {
        this.reqExperience = reqExperience;
    }
    public List<String> getPostTechStack() {
        return postTechStack;
    }
    public void setPostTechStack(List<String> postTechStack) {
        this.postTechStack = postTechStack;
    }
    public String getEmployerEmail() {
        return employerEmail;
    }
    public void setEmployerEmail(String employerEmail) {
        this.employerEmail = employerEmail;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }
    public Integer getOpenings() {
        return openings;
    }
    public void setOpenings(Integer openings) {
        this.openings = openings;
    }
    public JobPost() {
        super();
        // TODO Auto-generated constructor stub
    }
    @Override
    public String toString() {
        return "JobPost [postId=" + postId + ", postProfile=" + postProfile + ", postDesc=" + postDesc
                + ", reqExperience=" + reqExperience + ", postTechStack=" + postTechStack
                + ", employerEmail=" + employerEmail + ", location=" + location + ", openings=" + openings 
                + ", packageAmount=" + packageAmount + "]";
    }
}