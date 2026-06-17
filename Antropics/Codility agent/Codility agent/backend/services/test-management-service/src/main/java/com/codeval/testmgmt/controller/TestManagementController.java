package com.codeval.testmgmt.controller;

import com.codeval.testmgmt.dto.CreateTestRequest;
import com.codeval.testmgmt.dto.CandidateQuestionView;
import com.codeval.testmgmt.dto.CreateQuestionRequest;
import com.codeval.testmgmt.dto.GenerateQuestionsRequest;
import com.codeval.testmgmt.entity.CodingQuestionEntity;
import com.codeval.testmgmt.entity.TestEntity;
import com.codeval.testmgmt.service.AiQuestionService;
import com.codeval.testmgmt.service.TestManagementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test-management")
public class TestManagementController {
  private final TestManagementService testManagementService;
  private final AiQuestionService aiQuestionService;

  public TestManagementController(TestManagementService testManagementService, AiQuestionService aiQuestionService) {
    this.testManagementService = testManagementService;
    this.aiQuestionService = aiQuestionService;
  }

  @PostMapping("/tests")
  public ResponseEntity<TestEntity> createTest(@Valid @RequestBody CreateTestRequest request) {
    return ResponseEntity.ok(testManagementService.create(request));
  }

  @GetMapping("/tests")
  public ResponseEntity<List<TestEntity>> listTests() {
    return ResponseEntity.ok(testManagementService.list());
  }

  @PostMapping("/questions")
  public ResponseEntity<CodingQuestionEntity> createQuestion(@Valid @RequestBody CreateQuestionRequest request) {
    return ResponseEntity.ok(testManagementService.createQuestion(request));
  }

  @GetMapping("/questions/{questionId}/candidate")
  public ResponseEntity<CandidateQuestionView> getQuestionForCandidate(@PathVariable String questionId) {
    return ResponseEntity.ok(testManagementService.getQuestionForCandidate(questionId));
  }

  @PostMapping("/questions/generate")
  public ResponseEntity<Map<String, Object>> generateQuestions(@Valid @RequestBody GenerateQuestionsRequest request) {
    return ResponseEntity.ok(aiQuestionService.generateQuestions(request));
  }

  @GetMapping("/health")
  public ResponseEntity<Map<String, String>> health() {
    return ResponseEntity.ok(Map.of("service", "test-management-service", "status", "UP"));
  }
}
