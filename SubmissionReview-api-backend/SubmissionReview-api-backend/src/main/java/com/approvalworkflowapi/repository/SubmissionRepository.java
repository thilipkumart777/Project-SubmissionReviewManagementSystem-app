package com.approvalworkflowapi.repository;

import com.approvalworkflowapi.model.Submission;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SubmissionRepository extends MongoRepository<Submission, String> {
    List<Submission> findByContributorIdOrderByCreatedAtDesc(String contributorId);
    List<Submission> findAllByOrderByCreatedAtDesc();
}
