package com.sarthakab.jobportal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sarthakab.jobportal.model.Application;
import com.sarthakab.jobportal.model.User;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    Optional<Application> findByUserAndJobPostId(User user, Integer jobPostId);
    List<Application> findByUser(User user);
    long countByJobPostId(Integer jobPostId);
    List<Application> findByJobPostId(Integer jobPostId);
    long countByUser(User user);
    long countByUserAndStatus(User user, Application.Status status);
    long countByJobPostIdIn(java.util.Collection<Integer> jobIds);
    
    /**
     * Find active applications for a user (not REJECTED)
     * Active statuses: APPLIED, SHORTLISTED, INTERVIEW, HIRED
     */
    List<Application> findByUserAndStatusNot(User user, Application.Status status);
    
    /**
     * Check if user has any active application (not REJECTED)
     */
    boolean existsByUserAndStatusNot(User user, Application.Status status);
    
    /**
     * Count applications by status
     */
    long countByStatus(Application.Status status);
}
