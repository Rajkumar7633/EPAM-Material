package com.codeval.execution.dto;

public record ExecutionResultEvent(
    String jobId,
    String sessionId,
    String questionId,
    String language,
    int passed,
    int total,
    boolean submitted
) {
}
