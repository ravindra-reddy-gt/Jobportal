package com.sarthakab.jobportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sarthakab.jobportal.model.Quiz;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByCreatedBy(String createdBy);
    List<Quiz> findByJobPostId(Integer jobPostId);
    List<Quiz> findByJobPostIdIn(java.util.Collection<Integer> jobIds);
}
