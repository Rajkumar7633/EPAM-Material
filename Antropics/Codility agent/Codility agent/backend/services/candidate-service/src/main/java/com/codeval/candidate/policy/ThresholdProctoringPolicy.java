package com.codeval.candidate.policy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ThresholdProctoringPolicy implements ProctoringPolicy {
  private final int autoSubmitThreshold;

  public ThresholdProctoringPolicy(@Value("${proctoring.auto-submit-threshold:80}") int autoSubmitThreshold) {
    this.autoSubmitThreshold = autoSubmitThreshold;
  }

  @Override
  public boolean shouldAutoSubmit(int riskScore) {
    return riskScore >= autoSubmitThreshold;
  }
}
