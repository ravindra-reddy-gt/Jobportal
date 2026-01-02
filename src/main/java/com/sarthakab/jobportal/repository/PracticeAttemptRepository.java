package com.sarthakab.jobportal.repository;

import com.sarthakab.jobportal.model.PracticeAttempt;
import com.sarthakab.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PracticeAttemptRepository extends JpaRepository<PracticeAttempt, Long> {
    List<PracticeAttempt> findByUser(User user);
    List<PracticeAttempt> findByUserOrderByCompletedAtDesc(User user);
    long countByUser(User user);
}

