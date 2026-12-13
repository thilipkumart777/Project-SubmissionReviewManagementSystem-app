package com.approvalworkflowapi.dto;

import com.approvalworkflowapi.enums.SubmissionStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewRequest {
    @NotNull(message = "Status is required (APPROVED or REJECTED)")
    private SubmissionStatus status;

    private String reviewerComment;
}
