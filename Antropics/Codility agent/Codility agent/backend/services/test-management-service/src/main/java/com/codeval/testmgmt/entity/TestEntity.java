package com.codeval.testmgmt.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "tests")
public class TestEntity {
  @Id
  private String id;

  private String title;

  private TestStatus status = TestStatus.DRAFT;

  public String getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public TestStatus getStatus() {
    return status;
  }

  public void setStatus(TestStatus status) {
    this.status = status;
  }
}
