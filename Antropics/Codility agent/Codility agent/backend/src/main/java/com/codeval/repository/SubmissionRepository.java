package com.codeval.repository;

import com.codeval.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, UUID> {
    List<Submission> findByAssessmentUserId(UUID assessmentUserId);
    List<Submission> findByQuestionId(UUID questionId);
    List<Submission> findByAssessmentUserIdAndQuestionId(UUID assessmentUserId, UUID questionId);
    
    @Query("SELECT COUNT(s) FROM Submission s WHERE s.assessmentUserId = :assessmentUserId AND s.questionId = :questionId")
    Integer countSubmissionsForQuestion(@Param("assessmentUserId") UUID assessmentUserId, @Param("questionId") UUID questionId);
}
