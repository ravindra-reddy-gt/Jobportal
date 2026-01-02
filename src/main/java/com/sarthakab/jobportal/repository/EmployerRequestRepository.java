package com.sarthakab.jobportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sarthakab.jobportal.model.EmployerRequest;
import com.sarthakab.jobportal.model.User;

@Repository
public interface EmployerRequestRepository extends JpaRepository<EmployerRequest, Long> {
    List<EmployerRequest> findByUser(User user);
    long countByStatus(EmployerRequest.Status status);
}
