package com.approvalworkflowapi.service;

import com.approvalworkflowapi.dto.ReviewRequest;
import com.approvalworkflowapi.dto.SubmissionRequest;
import com.approvalworkflowapi.enums.SubmissionStatus;
import com.approvalworkflowapi.exception.BadRequestException;
import com.approvalworkflowapi.exception.ResourceNotFoundException;
import com.approvalworkflowapi.model.Submission;
import com.approvalworkflowapi.model.User;
import com.approvalworkflowapi.repository.SubmissionRepository;
import com.approvalworkflowapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private static final int MAX_RESUBMISSIONS = 2;

    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;

    public Submission createSubmission(SubmissionRequest request, String contributorEmail) {
        User contributor = userRepository.findByEmail(contributorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Contributor not found"));

        Submission submission = Submission.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .contentUrl(request.getContentUrl())
                .contributorId(contributor.getId())
                .contributorName(contributor.getName())
                .contributorEmail(contributor.getEmail())
                .status(SubmissionStatus.PENDING)
                .resubmissionCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return submissionRepository.save(submission);
    }

    public List<Submission> getMySubmissions(String contributorEmail) {
        User contributor = userRepository.findByEmail(contributorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Contributor not found"));
        return submissionRepository.findByContributorIdOrderByCreatedAtDesc(contributor.getId());
    }

    public Submission resubmit(String submissionId, SubmissionRequest request, String contributorEmail) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with ID: " + submissionId));

        if (!submission.getContributorEmail().equalsIgnoreCase(contributorEmail)) {
            throw new AccessDeniedException("You can only resubmit your own entries");
        }

        if (submission.getStatus() == SubmissionStatus.APPROVED) {
            throw new BadRequestException("Approved submissions cannot be resubmitted");
        }

        if (submission.getStatus() == SubmissionStatus.PENDING) {
            throw new BadRequestException("Submission is currently PENDING review; wait for reviewer evaluation before resubmitting");
        }

        if (submission.getResubmissionCount() >= MAX_RESUBMISSIONS) {
            throw new BadRequestException("Maximum resubmission limit (2) reached. Further resubmissions are not allowed.");
        }

        submission.setTitle(request.getTitle());
        submission.setDescription(request.getDescription());
        submission.setContentUrl(request.getContentUrl());
        submission.setStatus(SubmissionStatus.PENDING);
        submission.setReviewerComment(null);
        submission.setResubmissionCount(submission.getResubmissionCount() + 1);
        submission.setUpdatedAt(LocalDateTime.now());

        return submissionRepository.save(submission);
    }

    public List<Submission> getAllSubmissions() {
        return submissionRepository.findAllByOrderByCreatedAtDesc();
    }

    public Submission getSubmissionById(String id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with ID: " + id));
    }

    public Submission reviewSubmission(String submissionId, ReviewRequest request, String reviewerEmail) {
        if (request.getStatus() != SubmissionStatus.APPROVED && request.getStatus() != SubmissionStatus.REJECTED) {
            throw new BadRequestException("Review status must be either APPROVED or REJECTED");
        }

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with ID: " + submissionId));

        submission.setStatus(request.getStatus());
        submission.setReviewerComment(request.getReviewerComment());
        submission.setReviewedBy(reviewerEmail);
        submission.setUpdatedAt(LocalDateTime.now());

        return submissionRepository.save(submission);
    }
}
