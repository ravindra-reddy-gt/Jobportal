package com.sarthakab.jobportal.repository;

import com.sarthakab.jobportal.model.InterviewSession;
import com.sarthakab.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {
    List<InterviewSession> findByUserOrderByStartedAtDesc(User user);
    Optional<InterviewSession> findByUserAndStatus(User user, String status);
    List<InterviewSession> findByUserAndStatusOrderByStartedAtDesc(User user, String status);
    long countByUser(User user);
}

