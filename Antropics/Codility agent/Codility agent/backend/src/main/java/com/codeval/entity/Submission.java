package com.codeval.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "submissions", indexes = {
    @Index(name = "idx_submissions_assessment_user", columnList = "assessment_user_id"),
    @Index(name = "idx_submissions_question", columnList = "question_id"),
    @Index(name = "idx_submissions_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "assessment_user_id", nullable = false)
    private UUID assessmentUserId;

    @Column(name = "question_id", nullable = false)
    private UUID questionId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String code;

    @Column
    private String language = "JAVA";

    @Column(name = "submission_number")
    private Integer submissionNumber = 1;

    @Column(name = "is_auto_submitted")
    private Boolean isAutoSubmitted = false;

    @Enumerated(EnumType.STRING)
    @Column
    private SubmissionStatus status = SubmissionStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public enum SubmissionStatus {
        PENDING, COMPILING, RUNNING, COMPLETED, FAILED
    }
}
