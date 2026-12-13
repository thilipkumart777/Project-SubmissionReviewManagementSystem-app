package com.approvalworkflowapi.controller;

import com.approvalworkflowapi.dto.ReviewRequest;
import com.approvalworkflowapi.dto.SubmissionRequest;
import com.approvalworkflowapi.model.Submission;
import com.approvalworkflowapi.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping
    @PreAuthorize("hasRole('CONTRIBUTOR')")
    public ResponseEntity<Submission> createSubmission(
            @Valid @RequestBody SubmissionRequest request,
            Authentication authentication
    ) {
        Submission created = submissionService.createSubmission(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CONTRIBUTOR')")
    public ResponseEntity<List<Submission>> getMySubmissions(Authentication authentication) {
        return ResponseEntity.ok(submissionService.getMySubmissions(authentication.getName()));
    }

    @PutMapping("/{id}/resubmit")
    @PreAuthorize("hasRole('CONTRIBUTOR')")
    public ResponseEntity<Submission> resubmit(
            @PathVariable String id,
            @Valid @RequestBody SubmissionRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(submissionService.resubmit(id, request, authentication.getName()));
    }

    @GetMapping
    @PreAuthorize("hasRole('REVIEWER')")
    public ResponseEntity<List<Submission>> getAllSubmissions() {
        return ResponseEntity.ok(submissionService.getAllSubmissions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Submission> getSubmissionById(@PathVariable String id) {
        return ResponseEntity.ok(submissionService.getSubmissionById(id));
    }

    @PatchMapping("/{id}/review")
    @PreAuthorize("hasRole('REVIEWER')")
    public ResponseEntity<Submission> reviewSubmission(
            @PathVariable String id,
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(submissionService.reviewSubmission(id, request, authentication.getName()));
    }
}
