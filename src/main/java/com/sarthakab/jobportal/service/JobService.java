package com.sarthakab.jobportal.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sarthakab.jobportal.model.JobPost;
import com.sarthakab.jobportal.repository.JobRepo;

@Service
public class JobService {
	
	@Autowired
	private JobRepo repo;
	
	public JobPost addJob(JobPost jobPost) {
		return repo.save(jobPost);
	}
	
	public List<JobPost> getAllJobs(){
		return repo.findAll();
	}

	public JobPost getJobPostDetails(Integer postId) {
		System.out.println("Enter in service get job details");
		JobPost job = repo.findById(postId).orElse(new JobPost());
		System.out.println("Retrieved object:"+job);
		return job;
	}

	public void updateJobPost(JobPost jobPost) {
		repo.save(jobPost);		
	}

	public void deleteJobPost(int id) {
		repo.deleteById(id);
		
	}
	
	public List<JobPost> searchJobs(String query) {
		if (query == null || query.trim().isEmpty()) {
			return getAllJobs();
		}
		return repo.searchJobs(query.trim());
	}
	
	public List<JobPost> searchJobsByProfileAndLocation(String profile, String location) {
		String profileQuery = (profile != null && !profile.trim().isEmpty()) ? profile.trim() : null;
		String locationQuery = (location != null && !location.trim().isEmpty()) ? location.trim() : null;
		
		if (profileQuery == null && locationQuery == null) {
			return getAllJobs();
		}
		
		return repo.searchJobsByProfileAndLocation(profileQuery, locationQuery);
	}
}
