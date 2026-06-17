package com.codeval.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionDTO {
    private UUID id;
    private String title;
    private String description;
    private String problemStatement;
    private String exampleInput;
    private String exampleOutput;
    private String difficulty;
    private String topic;
    private String subtopic;
    private String sampleCode;
    private String explanation;
    private Boolean isDraft;
    private Integer version;
    private String status;
    private List<TestCaseDTO> testCases;
}
