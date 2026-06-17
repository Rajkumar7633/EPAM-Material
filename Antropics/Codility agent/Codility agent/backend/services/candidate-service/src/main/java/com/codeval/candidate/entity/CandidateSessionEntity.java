package com.codeval.candidate.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "candidate_sessions")
public class CandidateSessionEntity {
  @Id
  private String sessionId;

  private String sourceCode = "// Write your solution";

  private String questionId = "1";

  private String candidateEmail = "";

  private int durationSeconds = 3600;

  private Instant startedAt;

  private int runAttempts = 0;

  private int submitAttempts = 0;

  private Instant completedAt;

  private boolean submitted = false;

  private Instant updatedAt = Instant.now();

  public String getSessionId() {
    return sessionId;
  }

  public void setSessionId(String sessionId) {
    this.sessionId = sessionId;
  }

  public String getSourceCode() {
    return sourceCode;
  }

  public void setSourceCode(String sourceCode) {
    this.sourceCode = sourceCode;
  }

  public boolean isSubmitted() {
    return submitted;
  }

  public void setSubmitted(boolean submitted) {
    this.submitted = submitted;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
  }

  public String getQuestionId() {
    return questionId;
  }

  public void setQuestionId(String questionId) {
    this.questionId = questionId;
  }

  public String getCandidateEmail() {
    return candidateEmail;
  }

  public void setCandidateEmail(String candidateEmail) {
    this.candidateEmail = candidateEmail;
  }

  public int getDurationSeconds() {
    return durationSeconds;
  }

  public void setDurationSeconds(int durationSeconds) {
    this.durationSeconds = durationSeconds;
  }

  public Instant getStartedAt() {
    return startedAt;
  }

  public void setStartedAt(Instant startedAt) {
    this.startedAt = startedAt;
  }

  public int getRunAttempts() {
    return runAttempts;
  }

  public void setRunAttempts(int runAttempts) {
    this.runAttempts = runAttempts;
  }

  public int getSubmitAttempts() {
    return submitAttempts;
  }

  public void setSubmitAttempts(int submitAttempts) {
    this.submitAttempts = submitAttempts;
  }

  public Instant getCompletedAt() {
    return completedAt;
  }

  public void setCompletedAt(Instant completedAt) {
    this.completedAt = completedAt;
  }
}
