package com.codeval.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "assessments", indexes = {
    @Index(name = "idx_assessments_created_by", columnList = "created_by"),
    @Index(name = "idx_assessments_status", columnList = "status"),
    @Index(name = "idx_assessments_dates", columnList = "start_time,end_time")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assessment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes = 60;

    @Column(name = "max_submissions", nullable = false)
    private Integer maxSubmissions = 3;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "is_published")
    private Boolean isPublished = false;

    @Enumerated(EnumType.STRING)
    @Column
    private AssessmentStatus status = AssessmentStatus.DRAFT;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public enum AssessmentStatus {
        DRAFT, PUBLISHED, CLOSED
    }
}
