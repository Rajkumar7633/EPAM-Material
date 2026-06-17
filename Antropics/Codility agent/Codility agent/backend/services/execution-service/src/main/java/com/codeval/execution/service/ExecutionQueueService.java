package com.codeval.execution.service;

import com.codeval.execution.dto.ExecutionRequest;
import com.codeval.execution.dto.ExecutionResultEvent;
import com.codeval.execution.engine.ExecutionEngine;
import com.codeval.execution.engine.ExecutionOutcome;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ExecutionQueueService {
  private static final Logger log = LoggerFactory.getLogger(ExecutionQueueService.class);
  private static final String QUEUE_KEY = "execution:jobs";
  private static final String TIMELINE_KEY_PREFIX = "execution:timeline:";

  private final StringRedisTemplate redisTemplate;
  private final ObjectMapper objectMapper;
  private final KafkaTemplate<String, String> kafkaTemplate;
  private final ExecutionEngine executionEngine;
  private final int batchSize;

  @Value("${scoring.service.url:http://localhost:8085}")
  private String scoringServiceUrl;

  private final Map<String, String> status = new ConcurrentHashMap<>();
  private final Map<String, Map<String, Object>> jobResults = new ConcurrentHashMap<>();
  private final HttpClient httpClient = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(3)).build();

  public ExecutionQueueService(
      StringRedisTemplate redisTemplate,
      ObjectMapper objectMapper,
      KafkaTemplate<String, String> kafkaTemplate,
      ExecutionEngine executionEngine,
      @Value("${execution.queue-batch-size:25}") int batchSize) {
    this.redisTemplate = redisTemplate;
    this.objectMapper = objectMapper;
    this.kafkaTemplate = kafkaTemplate;
    this.executionEngine = executionEngine;
    this.batchSize = batchSize;
  }

  /**
   * Primary path: execute synchronously, return full result immediately.
   * Does NOT require Redis. Publishes to Kafka + direct REST to scoring as best-effort.
   */
  public Map<String, Object> executeSync(ExecutionRequest request, boolean submitted) {
    String jobId = UUID.randomUUID().toString();
    status.put(jobId, "RUNNING");

    ExecutionOutcome outcome;
    try {
      outcome = executionEngine.execute(request);
    } catch (Exception e) {
      log.warn("Execution engine error: {}", e.getMessage());
      outcome = new ExecutionOutcome(0, 10);
    }

    Map<String, Object> result = Map.of(
        "jobId", jobId,
        "status", "COMPLETED",
        "passed", outcome.passed(),
        "total", outcome.total(),
        "language", request.language()
    );
    jobResults.put(jobId, result);
    status.put(jobId, "COMPLETED");

    pushTimeline(jobId, request.sessionId(), request.questionId(), request.language(),
        submitted, outcome.passed(), outcome.total());
    publishKafka(jobId, request.sessionId(), request.questionId(), request.language(),
        outcome.passed(), outcome.total(), submitted);
    callScoringDirect(request.sessionId(), request.questionId(), request.language(),
        outcome.passed(), outcome.total(), submitted);

    return result;
  }

  /** Kept for compatibility — falls back to executeSync if Redis is unavailable. */
  public String enqueueRun(ExecutionRequest request, boolean submitted) {
    try {
      String jobId = UUID.randomUUID().toString();
      ExecutionJob job = new ExecutionJob(jobId, request.sessionId(), request.questionId(),
          request.language(), request.sourceCode(), submitted);
      redisTemplate.opsForList().rightPush(QUEUE_KEY, objectMapper.writeValueAsString(job));
      status.put(jobId, "QUEUED");
      return jobId;
    } catch (Exception e) {
      log.warn("Redis unavailable — falling back to sync execution");
      return (String) executeSync(request, submitted).get("jobId");
    }
  }

  public String getStatus(String jobId) {
    return status.getOrDefault(jobId, "UNKNOWN");
  }

  public Map<String, Object> getJobResult(String jobId) {
    return jobResults.getOrDefault(jobId,
        Map.of("jobId", jobId, "status", status.getOrDefault(jobId, "UNKNOWN")));
  }

  public List<Map<String, Object>> getSessionTimeline(String sessionId) {
    try {
      String key = TIMELINE_KEY_PREFIX + sessionId;
      List<String> raw = redisTemplate.opsForList().range(key, 0, 49);
      if (raw == null) return List.of();
      return raw.stream().map(item -> {
        try {
          @SuppressWarnings("unchecked")
          Map<String, Object> parsed = objectMapper.readValue(item, Map.class);
          return parsed;
        } catch (Exception ex) {
          return Map.<String, Object>of("message", "invalid_timeline_item");
        }
      }).toList();
    } catch (Exception e) {
      return List.of();
    }
  }

  @Scheduled(fixedDelay = 250)
  public void processQueue() {
    for (int i = 0; i < batchSize; i++) {
      String payload;
      try {
        payload = redisTemplate.opsForList().leftPop(QUEUE_KEY);
      } catch (Exception e) {
        return;
      }
      if (payload == null) return;
      try {
        ExecutionJob job = objectMapper.readValue(payload, ExecutionJob.class);
        status.put(job.jobId(), "RUNNING");
        ExecutionOutcome outcome = executionEngine.execute(
            new ExecutionRequest(job.sessionId(), job.questionId(), job.language(), job.sourceCode()));
        Map<String, Object> result = Map.of(
            "jobId", job.jobId(), "status", "COMPLETED",
            "passed", outcome.passed(), "total", outcome.total(), "language", job.language());
        jobResults.put(job.jobId(), result);
        pushTimeline(job.jobId(), job.sessionId(), job.questionId(), job.language(),
            job.submitted(), outcome.passed(), outcome.total());
        publishKafka(job.jobId(), job.sessionId(), job.questionId(), job.language(),
            outcome.passed(), outcome.total(), job.submitted());
        callScoringDirect(job.sessionId(), job.questionId(), job.language(),
            outcome.passed(), outcome.total(), job.submitted());
        status.put(job.jobId(), "COMPLETED");
      } catch (Exception ex) {
        log.warn("Queue processing error: {}", ex.getMessage());
      }
    }
  }

  private void pushTimeline(String jobId, String sessionId, String questionId, String language,
                             boolean submitted, int passed, int total) {
    try {
      String key = TIMELINE_KEY_PREFIX + sessionId;
      Map<String, Object> entry = Map.of(
          "jobId", jobId, "sessionId", sessionId, "questionId", questionId,
          "language", language, "submitted", submitted, "passed", passed, "total", total,
          "status", "COMPLETED", "timestamp", Instant.now().toString());
      redisTemplate.opsForList().leftPush(key, objectMapper.writeValueAsString(entry));
      redisTemplate.opsForList().trim(key, 0, 49);
    } catch (Exception ignored) {}
  }

  private void publishKafka(String jobId, String sessionId, String questionId, String language,
                             int passed, int total, boolean submitted) {
    try {
      ExecutionResultEvent event = new ExecutionResultEvent(
          jobId, sessionId, questionId, language, passed, total, submitted);
      kafkaTemplate.send("results", objectMapper.writeValueAsString(event));
    } catch (Exception ignored) {}
  }

  private void callScoringDirect(String sessionId, String questionId, String language,
                                  int passed, int total, boolean submitted) {
    try {
      String body = objectMapper.writeValueAsString(Map.of(
          "sessionId", sessionId, "questionId", questionId, "language", language,
          "passed", passed, "total", total, "submitted", submitted));
      HttpRequest req = HttpRequest.newBuilder()
          .uri(URI.create(scoringServiceUrl + "/api/scoring/ingest"))
          .header("Content-Type", "application/json")
          .POST(HttpRequest.BodyPublishers.ofString(body))
          .timeout(Duration.ofSeconds(3))
          .build();
      httpClient.send(req, HttpResponse.BodyHandlers.ofString());
    } catch (Exception e) {
      log.debug("Direct scoring call failed (Kafka may handle it): {}", e.getMessage());
    }
  }

  private record ExecutionJob(
      String jobId, String sessionId, String questionId,
      String language, String sourceCode, boolean submitted) {}
}
