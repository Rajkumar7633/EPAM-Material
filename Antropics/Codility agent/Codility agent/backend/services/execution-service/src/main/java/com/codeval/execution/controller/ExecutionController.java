package com.codeval.execution.controller;

import com.codeval.execution.dto.ExecutionRequest;
import com.codeval.execution.idempotency.IdempotencyService;
import com.codeval.execution.service.ExecutionQueueService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

@RestController
@RequestMapping("/api/execution")
public class ExecutionController {
  private final ExecutionQueueService executionQueueService;
  private final IdempotencyService idempotencyService;

  public ExecutionController(ExecutionQueueService executionQueueService, IdempotencyService idempotencyService) {
    this.executionQueueService = executionQueueService;
    this.idempotencyService = idempotencyService;
  }

  @PostMapping("/run")
  public ResponseEntity<Map<String, Object>> run(
      @Valid @RequestBody ExecutionRequest request,
      @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
    if (idempotencyKey != null && !idempotencyKey.isBlank()) {
      String existing = idempotencyService.getExistingJobId("run:" + idempotencyKey);
      if (existing != null) {
        Map<String, Object> cached = executionQueueService.getJobResult(existing);
        return ResponseEntity.ok(cached);
      }
    }
    Map<String, Object> result = executionQueueService.executeSync(request, false);
    if (idempotencyKey != null && !idempotencyKey.isBlank()) {
      idempotencyService.storeJobId("run:" + idempotencyKey, (String) result.get("jobId"));
    }
    return ResponseEntity.ok(result);
  }

  @PostMapping("/submit")
  public ResponseEntity<Map<String, Object>> submit(
      @Valid @RequestBody ExecutionRequest request,
      @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
    if (idempotencyKey != null && !idempotencyKey.isBlank()) {
      String existing = idempotencyService.getExistingJobId("submit:" + idempotencyKey);
      if (existing != null) {
        Map<String, Object> cached = executionQueueService.getJobResult(existing);
        return ResponseEntity.ok(cached);
      }
    }
    Map<String, Object> result = executionQueueService.executeSync(request, true);
    if (idempotencyKey != null && !idempotencyKey.isBlank()) {
      idempotencyService.storeJobId("submit:" + idempotencyKey, (String) result.get("jobId"));
    }
    return ResponseEntity.ok(result);
  }

  @GetMapping("/jobs/{jobId}")
  public ResponseEntity<Map<String, Object>> jobStatus(@PathVariable String jobId) {
    return ResponseEntity.ok(executionQueueService.getJobResult(jobId));
  }

  @GetMapping("/sessions/{sessionId}/timeline")
  public ResponseEntity<?> sessionTimeline(@PathVariable String sessionId) {
    return ResponseEntity.ok(executionQueueService.getSessionTimeline(sessionId));
  }

  @GetMapping("/health")
  public ResponseEntity<Map<String, String>> health() {
    return ResponseEntity.ok(Map.of("service", "execution-service", "status", "UP"));
  }
}
