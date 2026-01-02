package com.sarthakab.jobportal.repository;

import com.sarthakab.jobportal.model.PracticeQuiz;
import com.sarthakab.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PracticeQuizRepository extends JpaRepository<PracticeQuiz, Long> {
    List<PracticeQuiz> findByUserOrderByCreatedAtDesc(User user);
    long countByUser(User user);
}

