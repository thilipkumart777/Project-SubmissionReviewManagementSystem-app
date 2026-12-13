package com.approvalworkflowapi.config;

import com.approvalworkflowapi.enums.Role;
import com.approvalworkflowapi.enums.SubmissionStatus;
import com.approvalworkflowapi.model.Submission;
import com.approvalworkflowapi.model.User;
import com.approvalworkflowapi.repository.SubmissionRepository;
import com.approvalworkflowapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SubmissionRepository submissionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            String encodedPassword = passwordEncoder.encode("Password@123");
            userRepository.saveAll(List.of(
                    User.builder().name("Asha Nair").email("asha@contributor.test").password(encodedPassword)
                            .role(Role.CONTRIBUTOR).createdAt(LocalDateTime.parse("2026-12-13T10:00:00")).build(),
                    User.builder().name("Karthik Raj").email("karthik@contributor.test").password(encodedPassword)
                            .role(Role.CONTRIBUTOR).createdAt(LocalDateTime.parse("2026-12-13T10:02:00")).build(),
                    User.builder().name("Meera Sundaram").email("meera@contributor.test").password(encodedPassword)
                            .role(Role.CONTRIBUTOR).createdAt(LocalDateTime.parse("2026-12-13T10:04:00")).build(),
                    User.builder().name("Ravi Kumar").email("ravi@reviewer.test").password(encodedPassword)
                            .role(Role.REVIEWER).createdAt(LocalDateTime.parse("2026-12-13T10:06:00")).build(),
                    User.builder().name("Priya Menon").email("priya@reviewer.test").password(encodedPassword)
                            .role(Role.REVIEWER).createdAt(LocalDateTime.parse("2026-12-13T10:08:00")).build()
            ));
        }

        if (submissionRepository.count() == 0) {
            submissionRepository.saveAll(List.of(
                    Submission.builder().title("FSD-11 Spring Boot Architecture Document")
                            .description("Initial submission covering MongoDB schema design and JWT role-based security.")
                            .contentUrl("https://github.com/example/fsd11-architecture")
                            .contributorName("Asha Nair").contributorEmail("asha@contributor.test")
                            .status(SubmissionStatus.PENDING).reviewerComment(null).reviewedBy(null)
                            .resubmissionCount(0).createdAt(LocalDateTime.parse("2026-12-13T10:10:00"))
                            .updatedAt(LocalDateTime.parse("2026-12-13T10:10:00")).build(),
                    Submission.builder().title("REST API Endpoint Specification")
                            .description("Detailed endpoint documentation for contributor submission and reviewer evaluation.")
                            .contentUrl("https://github.com/example/fsd11-api-spec")
                            .contributorName("Asha Nair").contributorEmail("asha@contributor.test")
                            .status(SubmissionStatus.REJECTED)
                            .reviewerComment("Please add error response status codes for 400 and 403.")
                            .reviewedBy("ravi@reviewer.test").resubmissionCount(1)
                            .createdAt(LocalDateTime.parse("2026-12-13T09:00:00"))
                            .updatedAt(LocalDateTime.parse("2026-12-13T09:30:00")).build(),
                    Submission.builder().title("JWT Token Security & RBAC Filter Flow")
                            .description("Implementation of stateless JWT filter and role-based endpoint guards.")
                            .contentUrl("https://github.com/example/fsd11-jwt-rbac")
                            .contributorName("Karthik Raj").contributorEmail("karthik@contributor.test")
                            .status(SubmissionStatus.APPROVED)
                            .reviewerComment("Clean filter chain and role validation.")
                            .reviewedBy("ravi@reviewer.test").resubmissionCount(0)
                            .createdAt(LocalDateTime.parse("2026-12-13T08:30:00"))
                            .updatedAt(LocalDateTime.parse("2026-12-13T09:15:00")).build(),
                    Submission.builder().title("MongoDB Indexing & Persistence Layer")
                            .description("Unique email index and repository query optimization for submissions.")
                            .contentUrl("https://github.com/example/fsd11-mongodb")
                            .contributorName("Meera Sundaram").contributorEmail("meera@contributor.test")
                            .status(SubmissionStatus.REJECTED)
                            .reviewerComment("Maximum resubmission count reached; please review edge cases.")
                            .reviewedBy("priya@reviewer.test").resubmissionCount(2)
                            .createdAt(LocalDateTime.parse("2026-12-13T08:00:00"))
                            .updatedAt(LocalDateTime.parse("2026-12-13T09:45:00")).build(),
                    Submission.builder().title("Frontend Integration & CORS Policy")
                            .description("API contract and CORS configuration for React/Angular frontend client.")
                            .contentUrl("https://github.com/example/fsd11-cors")
                            .contributorName("Karthik Raj").contributorEmail("karthik@contributor.test")
                            .status(SubmissionStatus.PENDING).reviewerComment(null).reviewedBy(null)
                            .resubmissionCount(1).createdAt(LocalDateTime.parse("2026-12-13T10:25:00"))
                            .updatedAt(LocalDateTime.parse("2026-12-13T10:25:00")).build()
            ));
        }
    }
}