package com.sarthakab.jobportal.repository;

import com.sarthakab.jobportal.model.PracticeAnswer;
import com.sarthakab.jobportal.model.PracticeAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PracticeAnswerRepository extends JpaRepository<PracticeAnswer, Long> {
    List<PracticeAnswer> findByPracticeAttemptOrderByIdAsc(PracticeAttempt practiceAttempt);
}

