package com.sarthakab.jobportal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sarthakab.jobportal.model.QuizAttempt;
import com.sarthakab.jobportal.model.User;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByUser(User user);
    List<QuizAttempt> findByQuizId(Long quizId);
    Optional<QuizAttempt> findFirstByQuizIdAndUserOrderByCreatedAtDesc(Long quizId, User user);
}
