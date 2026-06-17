package com.codeval.execution.engine;

import com.codeval.execution.dto.ExecutionRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class Judge0ExecutionEngineTest {

  @Test
  void fallbackExecutionReturnsScoreWithinRange() {
    Judge0ExecutionEngine engine = new Judge0ExecutionEngine(
        10,
        false,
        "",
        "",
        1000,
        new ObjectMapper()
    );

    ExecutionOutcome outcome = engine.execute(new ExecutionRequest("s1", "q1", "java", "class Main {}"));

    assertTrue(outcome.passed() >= 0);
    assertTrue(outcome.passed() <= outcome.total());
    assertTrue(outcome.total() == 10);
  }
}
