package com.codeval.scoring.policy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PassRateScoringPolicyTest {

  @Test
  void computesPercentageScore() {
    PassRateScoringPolicy policy = new PassRateScoringPolicy();
    assertEquals(70.0, policy.score(7, 10));
    assertEquals(0.0, policy.score(0, 0));
  }
}
