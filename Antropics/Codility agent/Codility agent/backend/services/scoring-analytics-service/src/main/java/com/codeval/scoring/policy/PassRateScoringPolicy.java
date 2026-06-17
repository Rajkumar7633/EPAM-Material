package com.codeval.scoring.policy;

import org.springframework.stereotype.Component;

@Component
public class PassRateScoringPolicy implements ScoringPolicy {
  @Override
  public double score(int passed, int total) {
    return total == 0 ? 0.0 : (passed * 100.0) / total;
  }
}
