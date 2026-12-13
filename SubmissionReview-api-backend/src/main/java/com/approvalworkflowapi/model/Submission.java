package com.approvalworkflowapi.model;

import com.approvalworkflowapi.enums.SubmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "submissions")
public class Submission {
    @Id
    private String id;

    private String title;
    private String description;
    private String contentUrl;

    private String contributorId;
    private String contributorName;
    private String contributorEmail;

    private SubmissionStatus status;
    private String reviewerComment;
    private String reviewedBy;

    private int resubmissionCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
