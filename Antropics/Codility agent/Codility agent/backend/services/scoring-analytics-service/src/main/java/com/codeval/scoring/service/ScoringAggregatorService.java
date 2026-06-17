package com.codeval.scoring.service;

import com.codeval.scoring.dto.ExecutionResultEvent;
import com.codeval.scoring.entity.ScoreEntryEntity;
import com.codeval.scoring.entity.DeadLetterEventEntity;
import com.codeval.scoring.policy.ScoringPolicy;
import com.codeval.scoring.repository.DeadLetterEventRepository;
import com.codeval.scoring.repository.ScoreEntryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.Instant;

@Service
public class ScoringAggregatorService {
  private final ObjectMapper objectMapper;
  private final ScoringPolicy scoringPolicy;
  private final ScoreEntryRepository scoreEntryRepository;
  private final DeadLetterEventRepository deadLetterEventRepository;

  public ScoringAggregatorService(
      ObjectMapper objectMapper,
      ScoringPolicy scoringPolicy,
      ScoreEntryRepository scoreEntryRepository,
      DeadLetterEventRepository deadLetterEventRepository) {
    this.objectMapper = objectMapper;
    this.scoringPolicy = scoringPolicy;
    this.scoreEntryRepository = scoreEntryRepository;
    this.deadLetterEventRepository = deadLetterEventRepository;
  }

  @KafkaListener(topics = "results", groupId = "scoring-analytics-service")
  public void consumeResult(String payload) {
    try {
      ExecutionResultEvent event = objectMapper.readValue(payload, ExecutionResultEvent.class);
      double score = scoringPolicy.score(event.passed(), event.total());
      ScoreEntryEntity entry = scoreEntryRepository.findBySessionId(event.sessionId()).orElseGet(ScoreEntryEntity::new);
      entry.setSessionId(event.sessionId());
      entry.setQuestionId(event.questionId());
      entry.setLanguage(event.language());
      entry.setPassed(event.passed());
      entry.setTotal(event.total());
      entry.setScore(score);
      entry.setSubmitted(event.submitted());
      entry.setUpdatedAt(Instant.now());
      scoreEntryRepository.save(entry);
    } catch (Exception ex) {
      DeadLetterEventEntity dead = new DeadLetterEventEntity();
      dead.setPayload(payload.length() > 9000 ? payload.substring(0, 9000) : payload);
      dead.setReason(ex.getMessage() == null ? "parse_error" : ex.getMessage());
      deadLetterEventRepository.save(dead);
    }
  }

  public Map<String, Double> getLatestScores() {
    Map<String, Double> dbScores = new LinkedHashMap<>();
    scoreEntryRepository.findAll().forEach(entry -> dbScores.put(entry.getSessionId(), entry.getScore()));
    return dbScores;
  }

  public List<Map.Entry<String, Double>> getLeaderboard() {
    return scoreEntryRepository.findTop100ByOrderByScoreDesc().stream()
        .map(entry -> Map.entry(entry.getSessionId(), entry.getScore()))
        .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
        .toList();
  }

  public List<Map.Entry<String, Double>> getLeaderboardPage(int page, int size) {
    return scoreEntryRepository.findAll(PageRequest.of(page, size)).stream()
        .map(entry -> Map.entry(entry.getSessionId(), entry.getScore()))
        .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
        .toList();
  }

  public void ingestDirect(String sessionId, String questionId, String language,
                            int passed, int total, boolean submitted) {
    double score = scoringPolicy.score(passed, total);
    ScoreEntryEntity entry = scoreEntryRepository.findBySessionId(sessionId)
        .orElseGet(ScoreEntryEntity::new);
    entry.setSessionId(sessionId);
    entry.setQuestionId(questionId);
    entry.setLanguage(language);
    entry.setPassed(passed);
    entry.setTotal(total);
    entry.setScore(score);
    entry.setSubmitted(submitted);
    entry.setUpdatedAt(Instant.now());
    scoreEntryRepository.save(entry);
  }

  public Map<String, Object> getResultBySession(String sessionId) {
    return scoreEntryRepository.findBySessionId(sessionId)
        .map(entry -> Map.<String, Object>of(
            "sessionId", entry.getSessionId(),
            "questionId", entry.getQuestionId(),
            "language", entry.getLanguage(),
            "passed", entry.getPassed(),
            "total", entry.getTotal(),
            "score", entry.getScore(),
            "submitted", entry.isSubmitted(),
            "updatedAt", entry.getUpdatedAt().toString()
        ))
        .orElse(Map.of("sessionId", sessionId, "score", 0.0, "submitted", false));
  }

  public List<Map<String, Object>> allResults() {
    return scoreEntryRepository.findAll().stream().map(entry -> Map.<String, Object>of(
        "sessionId", entry.getSessionId(),
        "questionId", entry.getQuestionId(),
        "language", entry.getLanguage(),
        "passed", entry.getPassed(),
        "total", entry.getTotal(),
        "score", entry.getScore(),
        "submitted", entry.isSubmitted(),
        "updatedAt", entry.getUpdatedAt().toString()
    )).toList();
  }
}
