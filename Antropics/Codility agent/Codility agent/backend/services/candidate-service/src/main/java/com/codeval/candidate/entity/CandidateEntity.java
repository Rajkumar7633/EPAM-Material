package com.codeval.candidate.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "candidates")
public class CandidateEntity {
  @Id
  private String id;

  @Indexed(unique = true)
  private String email;

  private String fullName;

  private CandidateState state = CandidateState.NOT_STARTED;

  public String getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getFullName() {
    return fullName;
  }

  public void setFullName(String fullName) {
    this.fullName = fullName;
  }

  public CandidateState getState() {
    return state;
  }

  public void setState(CandidateState state) {
    this.state = state;
  }
}
