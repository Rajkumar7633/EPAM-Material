package com.codeval.scoring.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "dead_letter_events")
public class DeadLetterEventEntity {
  @Id
  private String id;

  private String payload;

  private String reason;

  @Indexed
  private Instant createdAt = Instant.now();

  public String getId() { return id; }
  public String getPayload() { return payload; }
  public void setPayload(String payload) { this.payload = payload; }
  public String getReason() { return reason; }
  public void setReason(String reason) { this.reason = reason; }
  public Instant getCreatedAt() { return createdAt; }
}
