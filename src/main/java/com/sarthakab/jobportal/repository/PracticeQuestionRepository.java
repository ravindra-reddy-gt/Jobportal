package com.sarthakab.jobportal.repository;

import com.sarthakab.jobportal.model.PracticeQuestion;
import com.sarthakab.jobportal.model.PracticeQuiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PracticeQuestionRepository extends JpaRepository<PracticeQuestion, Long> {
    List<PracticeQuestion> findByPracticeQuizOrderByQuestionNumberAsc(PracticeQuiz practiceQuiz);
}

