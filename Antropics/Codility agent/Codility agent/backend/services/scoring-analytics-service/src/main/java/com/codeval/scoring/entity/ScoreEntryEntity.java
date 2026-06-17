package com.codeval.scoring.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "score_entries")
public class ScoreEntryEntity {
  @Id
  private String id;

  @Indexed(unique = true)
  private String sessionId;

  private String questionId;

  private String language;

  private int passed;

  private int total;

  private double score;

  private boolean submitted;

  @Indexed
  private Instant updatedAt = Instant.now();

  public String getId() { return id; }
  public String getSessionId() { return sessionId; }
  public void setSessionId(String sessionId) { this.sessionId = sessionId; }
  public String getQuestionId() { return questionId; }
  public void setQuestionId(String questionId) { this.questionId = questionId; }
  public String getLanguage() { return language; }
  public void setLanguage(String language) { this.language = language; }
  public int getPassed() { return passed; }
  public void setPassed(int passed) { this.passed = passed; }
  public int getTotal() { return total; }
  public void setTotal(int total) { this.total = total; }
  public double getScore() { return score; }
  public void setScore(double score) { this.score = score; }
  public boolean isSubmitted() { return submitted; }
  public void setSubmitted(boolean submitted) { this.submitted = submitted; }
  public Instant getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
