package com.sarthakab.jobportal.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sarthakab.jobportal.model.CareerRecommendation;
import com.sarthakab.jobportal.model.User;

@Repository
public interface CareerRecommendationRepository extends JpaRepository<CareerRecommendation, Long> {
    
    List<CareerRecommendation> findByUser(User user);
    
    List<CareerRecommendation> findByUserAndType(User user, CareerRecommendation.RecommendationType type);
    
    List<CareerRecommendation> findByUserOrderByPriorityDescCreatedAtDesc(User user);
    
    @Query("SELECT r FROM CareerRecommendation r WHERE r.user = :user AND r.expiresAt > :now ORDER BY r.priority DESC, r.createdAt DESC")
    List<CareerRecommendation> findActiveRecommendations(@Param("user") User user, @Param("now") LocalDateTime now);
    
    long countByUserAndViewedFalse(User user);
    
    List<CareerRecommendation> findByUserAndViewedFalseOrderByPriorityDescCreatedAtDesc(User user);
}

