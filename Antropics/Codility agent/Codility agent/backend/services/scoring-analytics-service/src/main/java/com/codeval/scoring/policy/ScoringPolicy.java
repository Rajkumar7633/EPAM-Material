package com.codeval.scoring.policy;

public interface ScoringPolicy {
  double score(int passed, int total);
}
