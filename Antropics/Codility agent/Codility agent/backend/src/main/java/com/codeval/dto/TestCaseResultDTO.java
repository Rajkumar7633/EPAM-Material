package com.codeval.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestCaseResultDTO {
    private UUID id;
    private UUID testCaseId;
    private String status;
    private String actualOutput;
    private String errorMessage;
    private Integer executionTimeMs;
    private Boolean isVisible;
}
