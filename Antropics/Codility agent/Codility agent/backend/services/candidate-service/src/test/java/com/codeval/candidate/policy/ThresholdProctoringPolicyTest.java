package com.codeval.candidate.policy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ThresholdProctoringPolicyTest {

  @Test
  void autoSubmitTriggersAtOrAboveThreshold() {
    ThresholdProctoringPolicy policy = new ThresholdProctoringPolicy(80);
    assertFalse(policy.shouldAutoSubmit(79));
    assertTrue(policy.shouldAutoSubmit(80));
    assertTrue(policy.shouldAutoSubmit(95));
  }
}
