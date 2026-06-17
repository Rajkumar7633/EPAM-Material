package com.codeval.execution.engine;

import com.codeval.execution.dto.ExecutionRequest;

public interface ExecutionEngine {
  ExecutionOutcome execute(ExecutionRequest request);
}
