package com.codeval.controller;

import com.codeval.entity.Assessment;
import com.codeval.service.AssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assessments")
@RequiredArgsConstructor
public class AssessmentController {
    
    private final AssessmentService assessmentService;
    
    @PostMapping
    public ResponseEntity<Assessment> createAssessment(@RequestBody Map<String, Object> request) {
        Assessment assessment = assessmentService.createAssessment(
            (String) request.get("title"),
            (String) request.get("description"),
            (Integer) request.get("durationMinutes"),
            (Integer) request.get("submitLimit"),
            (Long) request.get("createdBy")
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(assessment);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Assessment> getAssessment(@PathVariable Long id) {
        return ResponseEntity.ok(assessmentService.getAssessment(id));
    }
    
    @GetMapping
    public ResponseEntity<List<Assessment>> getPublishedAssessments() {
        return ResponseEntity.ok(assessmentService.getPublishedAssessments());
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Assessment>> getUserAssessments(@PathVariable Long userId) {
        return ResponseEntity.ok(assessmentService.getUserAssessments(userId));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Assessment> updateAssessment(@PathVariable Long id, 
                                                      @RequestBody Map<String, Object> request) {
        Assessment assessment = assessmentService.updateAssessment(
            id,
            (String) request.get("title"),
            (String) request.get("description"),
            (Integer) request.get("durationMinutes"),
            (Integer) request.get("submitLimit")
        );
        return ResponseEntity.ok(assessment);
    }
    
    @PostMapping("/{id}/publish")
    public ResponseEntity<Assessment> publishAssessment(@PathVariable Long id) {
        return ResponseEntity.ok(assessmentService.publishAssessment(id));
    }
}
