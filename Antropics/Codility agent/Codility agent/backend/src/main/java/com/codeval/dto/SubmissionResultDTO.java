package com.codeval.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionResultDTO {
    private UUID id;
    private UUID submissionId;
    private Integer totalTestCases;
    private Integer passedTestCases;
    private Integer score;
    private BigDecimal percentage;
    private Integer passedVisibleCases;
    private Integer passedHiddenCases;
    private Integer totalVisibleCases;
    private Integer totalHiddenCases;
    private List<TestCaseResultDTO> testCaseResults;
}
