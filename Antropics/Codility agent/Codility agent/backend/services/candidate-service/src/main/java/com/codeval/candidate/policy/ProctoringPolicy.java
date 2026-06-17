package com.codeval.candidate.policy;

public interface ProctoringPolicy {
  boolean shouldAutoSubmit(int riskScore);
}
