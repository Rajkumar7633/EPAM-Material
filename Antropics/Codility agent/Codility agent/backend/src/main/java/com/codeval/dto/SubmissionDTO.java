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
public class SubmissionDTO {
    private UUID id;
    private UUID questionId;
    private String code;
    private String language;
    private Integer submissionNumber;
    private Boolean isAutoSubmitted;
    private String status;
    private SubmissionResultDTO result;
}
