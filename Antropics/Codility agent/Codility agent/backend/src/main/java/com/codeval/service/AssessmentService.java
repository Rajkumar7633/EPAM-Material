package com.codeval.service;

import com.codeval.entity.Assessment;
import com.codeval.repository.AssessmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssessmentService {
    
    private final AssessmentRepository assessmentRepository;
    
    @Transactional
    public Assessment createAssessment(String title, String description, int durationMinutes, 
                                      int submitLimit, Long createdBy) {
        Assessment assessment = Assessment.builder()
            .title(title)
            .description(description)
            .durationMinutes(durationMinutes)
            .submitLimit(submitLimit)
            .createdBy(createdBy)
            .status("DRAFT")
            .createdAt(LocalDateTime.now())
            .build();
        
        return assessmentRepository.save(assessment);
    }
    
    @Transactional
    public Assessment updateAssessment(Long id, String title, String description, 
                                      int durationMinutes, int submitLimit) {
        Assessment assessment = assessmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Assessment not found"));
        
        assessment.setTitle(title);
        assessment.setDescription(description);
        assessment.setDurationMinutes(durationMinutes);
        assessment.setSubmitLimit(submitLimit);
        assessment.setUpdatedAt(LocalDateTime.now());
        
        return assessmentRepository.save(assessment);
    }
    
    @Transactional
    public Assessment publishAssessment(Long id) {
        Assessment assessment = assessmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Assessment not found"));
        
        assessment.setStatus("PUBLISHED");
        assessment.setPublishedAt(LocalDateTime.now());
        
        return assessmentRepository.save(assessment);
    }
    
    public Assessment getAssessment(Long id) {
        return assessmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Assessment not found"));
    }
    
    public List<Assessment> getPublishedAssessments() {
        return assessmentRepository.findByStatus("PUBLISHED");
    }
    
    public List<Assessment> getUserAssessments(Long userId) {
        return assessmentRepository.findByCreatedBy(userId);
    }
}
