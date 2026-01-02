package com.sarthakab.jobportal.repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sarthakab.jobportal.model.JobPost;

@Repository
public interface JobRepo extends JpaRepository<JobPost, Integer> {
    java.util.List<JobPost> findByEmployerEmail(String employerEmail);
    
    // Search by profile/title
    List<JobPost> findByPostProfileContainingIgnoreCase(String profile);
    
    // Search by location
    List<JobPost> findByLocationContainingIgnoreCase(String location);
    
    // Search by both profile and location
    @Query("SELECT j FROM JobPost j WHERE " +
           "LOWER(j.postProfile) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(j.location) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(j.postDesc) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<JobPost> searchJobs(@Param("query") String query);
    
    // Search by profile and location separately
    @Query("SELECT j FROM JobPost j WHERE " +
           "(LOWER(j.postProfile) LIKE LOWER(CONCAT('%', :profile, '%')) OR :profile IS NULL OR :profile = '') AND " +
           "(LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')) OR :location IS NULL OR :location = '')")
    List<JobPost> searchJobsByProfileAndLocation(@Param("profile") String profile, @Param("location") String location);
}