package com.codeval.testmgmt.service;

import com.codeval.testmgmt.dto.GenerateQuestionsRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

@Service
public class AiQuestionService {
  private final String agentServiceBaseUrl;
  private final int timeoutMs;
  private final ObjectMapper objectMapper;
  private final HttpClient httpClient;

  public AiQuestionService(
      @Value("${agent-service.base-url:http://localhost:8090}") String agentServiceBaseUrl,
      @Value("${agent-service.timeout-ms:10000}") int timeoutMs,
      ObjectMapper objectMapper) {
    this.agentServiceBaseUrl = agentServiceBaseUrl;
    this.timeoutMs = timeoutMs;
    this.objectMapper = objectMapper;
    this.httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofMillis(timeoutMs))
        .build();
  }

  public Map<String, Object> generateQuestions(GenerateQuestionsRequest request) {
    try {
      String payload = objectMapper.writeValueAsString(request);
      HttpRequest httpRequest = HttpRequest.newBuilder()
          .uri(URI.create(agentServiceBaseUrl + "/generate-questions"))
          .header("Content-Type", "application/json")
          .timeout(Duration.ofMillis(timeoutMs))
          .POST(HttpRequest.BodyPublishers.ofString(payload))
          .build();
      HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
      JsonNode body = objectMapper.readTree(response.body());
      return Map.of(
          "provider", body.path("provider").asText("none"),
          "topic", body.path("topic").asText(request.topic()),
          "difficulty", body.path("difficulty").asText(request.difficulty()),
          "count", request.count(),
          "statusCode", response.statusCode()
      );
    } catch (Exception ex) {
      throw new IllegalStateException("Failed to call agent-service for question generation", ex);
    }
  }
}
