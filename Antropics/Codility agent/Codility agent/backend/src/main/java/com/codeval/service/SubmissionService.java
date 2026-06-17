package com.codeval.service;

import com.codeval.dto.SubmissionDTO;
import com.codeval.dto.SubmissionResultDTO;
import com.codeval.dto.TestCaseResultDTO;
import com.codeval.entity.Submission;
import com.codeval.entity.Question;
import com.codeval.entity.TestCase;
import com.codeval.repository.SubmissionRepository;
import com.codeval.repository.QuestionRepository;
import com.codeval.repository.TestCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubmissionService {
    
    private final SubmissionRepository submissionRepository;
    private final QuestionRepository questionRepository;
    private final TestCaseRepository testCaseRepository;
    private final ExecutionService executionService;
    
    @Transactional
    public Submission createSubmission(Long userId, Long questionId, String code, Long assessmentId) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new RuntimeException("Question not found"));
        
        Submission submission = Submission.builder()
            .userId(userId)
            .questionId(questionId)
            .assessmentId(assessmentId)
            .code(code)
            .status("SUBMITTED")
            .createdAt(LocalDateTime.now())
            .build();
        
        return submissionRepository.save(submission);
    }
    
    @Transactional
    public SubmissionResultDTO evaluateSubmission(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
            .orElseThrow(() -> new RuntimeException("Submission not found"));
        
        Question question = questionRepository.findById(submission.getQuestionId())
            .orElseThrow(() -> new RuntimeException("Question not found"));
        
        List<TestCase> testCases = testCaseRepository.findByQuestionId(question.getId());
        
        List<TestCaseResultDTO> testResults = testCases.stream()
            .map(testCase -> executionService.runTestCase(submission.getCode(), testCase))
            .collect(Collectors.toList());
        
        long passedCount = testResults.stream().filter(r -> r.isPassed()).count();
        double percentage = (passedCount * 100.0) / testCases.size();
        
        submission.setStatus("EVALUATED");
        submission.setScore((int) percentage);
        submission.setEvaluatedAt(LocalDateTime.now());
        submissionRepository.save(submission);
        
        return SubmissionResultDTO.builder()
            .submissionId(submissionId)
            .questionId(question.getId())
            .questionTitle(question.getTitle())
            .passedTestCases((int) passedCount)
            .totalTestCases(testCases.size())
            .percentage(percentage)
            .testCaseResults(testResults)
            .submittedCode(submission.getCode())
            .build();
    }
    
    public List<Submission> getUserSubmissions(Long userId, Long assessmentId) {
        return submissionRepository.findByUserIdAndAssessmentId(userId, assessmentId);
    }
    
    public Submission getLatestSubmission(Long userId, Long questionId) {
        return submissionRepository.findLatestByUserAndQuestion(userId, questionId);
    }
}
