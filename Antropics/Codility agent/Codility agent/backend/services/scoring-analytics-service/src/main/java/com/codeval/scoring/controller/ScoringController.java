package com.codeval.scoring.controller;

import com.codeval.scoring.service.ScoringAggregatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scoring")
public class ScoringController {
  private final ScoringAggregatorService scoringAggregatorService;

  public ScoringController(ScoringAggregatorService scoringAggregatorService) {
    this.scoringAggregatorService = scoringAggregatorService;
  }

  @GetMapping("/leaderboard")
  public ResponseEntity<List<Map.Entry<String, Double>>> leaderboard() {
    return ResponseEntity.ok(scoringAggregatorService.getLeaderboard());
  }

  @GetMapping("/leaderboard/page")
  public ResponseEntity<List<Map.Entry<String, Double>>> leaderboardPage(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "25") int size) {
    return ResponseEntity.ok(scoringAggregatorService.getLeaderboardPage(page, size));
  }

  @GetMapping("/analytics")
  public ResponseEntity<Map<String, Double>> analytics() {
    return ResponseEntity.ok(scoringAggregatorService.getLatestScores());
  }

  @GetMapping("/results/{sessionId}")
  public ResponseEntity<Map<String, Object>> resultBySession(@PathVariable String sessionId) {
    return ResponseEntity.ok(scoringAggregatorService.getResultBySession(sessionId));
  }

  @GetMapping("/results")
  public ResponseEntity<List<Map<String, Object>>> allResults() {
    return ResponseEntity.ok(scoringAggregatorService.allResults());
  }

  @PostMapping("/ingest")
  public ResponseEntity<Map<String, String>> ingest(@RequestBody Map<String, Object> body) {
    String sessionId = (String) body.get("sessionId");
    String questionId = (String) body.getOrDefault("questionId", "");
    String language   = (String) body.getOrDefault("language", "");
    int passed    = body.containsKey("passed")    ? ((Number) body.get("passed")).intValue()    : 0;
    int total     = body.containsKey("total")     ? ((Number) body.get("total")).intValue()     : 0;
    boolean submitted = Boolean.TRUE.equals(body.get("submitted"));
    scoringAggregatorService.ingestDirect(sessionId, questionId, language, passed, total, submitted);
    return ResponseEntity.ok(Map.of("status", "ok", "sessionId", sessionId));
  }

  @GetMapping("/health")
  public ResponseEntity<Map<String, String>> health() {
    return ResponseEntity.ok(Map.of("service", "scoring-analytics-service", "status", "UP"));
  }
}
