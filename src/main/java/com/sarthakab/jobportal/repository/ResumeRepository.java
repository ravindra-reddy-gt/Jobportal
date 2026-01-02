package com.sarthakab.jobportal.repository;

import com.sarthakab.jobportal.model.Resume;
import com.sarthakab.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {
    Optional<Resume> findByUser(User user);
    boolean existsByUser(User user);
    void deleteByUser(User user);
}

