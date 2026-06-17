package com.codeval.controller;

import com.codeval.dto.SubmissionDTO;
import com.codeval.dto.SubmissionResultDTO;
import com.codeval.entity.Submission;
import com.codeval.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {
    
    private final SubmissionService submissionService;
    
    @PostMapping
    public ResponseEntity<SubmissionResultDTO> submitCode(@RequestBody Map<String, Object> request) {
        Submission submission = submissionService.createSubmission(
            (Long) request.get("userId"),
            (Long) request.get("questionId"),
            (String) request.get("code"),
            (Long) request.get("assessmentId")
        );
        
        SubmissionResultDTO result = submissionService.evaluateSubmission(submission.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
    @GetMapping("/{submissionId}")
    public ResponseEntity<SubmissionResultDTO> getSubmissionResult(@PathVariable Long submissionId) {
        Submission submission = submissionService.getLatestSubmission(null, null);
        SubmissionResultDTO result = submissionService.evaluateSubmission(submissionId);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/user/{userId}/assessment/{assessmentId}")
    public ResponseEntity<List<Submission>> getUserSubmissions(@PathVariable Long userId, 
                                                              @PathVariable Long assessmentId) {
        return ResponseEntity.ok(submissionService.getUserSubmissions(userId, assessmentId));
    }
    
    @GetMapping("/user/{userId}/question/{questionId}/latest")
    public ResponseEntity<Submission> getLatestSubmission(@PathVariable Long userId, 
                                                         @PathVariable Long questionId) {
        Submission submission = submissionService.getLatestSubmission(userId, questionId);
        return submission != null ? ResponseEntity.ok(submission) : ResponseEntity.notFound().build();
    }
}
