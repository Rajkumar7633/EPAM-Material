package com.codeval.testmanagement.controller;

import com.codeval.testmanagement.dto.*;
import com.codeval.testmanagement.service.QuestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/questions")
public class AdminQuestionController {

    private final QuestionService questionService;

    public AdminQuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public ResponseEntity<QuestionListResponse> getQuestions(
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) String subtopic,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean published) {
        try {
            QuestionFilter filter = new QuestionFilter(difficulty, topic, subtopic, search, published);
            
            QuestionListResponse response = questionService.getQuestions(filter);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{questionId}")
    public ResponseEntity<QuestionDetailResponse> getQuestion(@PathVariable String questionId) {
        try {
            QuestionDetailResponse response = questionService.getQuestionById(questionId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/generate")
    public ResponseEntity<QuestionGenerationResponse> generateQuestions(@RequestBody QuestionGenerationRequest request) {
        try {
            QuestionGenerationResponse response = questionService.generateQuestions(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                new QuestionGenerationResponse(false, e.getMessage(), null)
            );
        }
    }

    @PostMapping("/{questionId}/drafts")
    public ResponseEntity<Map<String, String>> saveDraft(@PathVariable String questionId, @RequestBody QuestionDraftRequest request) {
        try {
            questionService.saveDraft(questionId, request);
            return ResponseEntity.ok(Map.of("message", "Draft saved successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{questionId}/publish")
    public ResponseEntity<Map<String, String>> publishQuestion(@PathVariable String questionId, @RequestBody QuestionPublishRequest request) {
        try {
            questionService.publishQuestion(questionId, request);
            return ResponseEntity.ok(Map.of("message", "Question published successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{questionId}/test")
    public ResponseEntity<QuestionTestResponse> testQuestion(@PathVariable String questionId, @RequestBody QuestionTestRequest request) {
        try {
            QuestionTestResponse response = questionService.testQuestion(questionId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                new QuestionTestResponse(false, e.getMessage(), null)
            );
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Map<String, String>> deleteQuestions(@RequestBody QuestionDeleteRequest request) {
        try {
            questionService.deleteQuestions(request.getQuestionIds());
            return ResponseEntity.ok(Map.of("message", "Questions deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        try {
            Map<String, Object> stats = questionService.getDashboardStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
