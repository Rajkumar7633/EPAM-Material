package com.codeval.repository;

import com.codeval.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, UUID> {
    List<Assessment> findByCreatedBy(UUID createdBy);
    List<Assessment> findByStatus(Assessment.AssessmentStatus status);
    List<Assessment> findByIsPublishedTrue();
}
