package com.codeval.service;

import com.codeval.dto.QuestionDTO;
import com.codeval.dto.TestCaseDTO;
import com.codeval.entity.Question;
import com.codeval.entity.TestCase;
import com.codeval.repository.QuestionRepository;
import com.codeval.repository.TestCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final TestCaseRepository testCaseRepository;

    @Transactional
    public QuestionDTO createQuestion(QuestionDTO dto, UUID createdBy) {
        Question question = Question.builder()
            .title(dto.getTitle())
            .description(dto.getDescription())
            .problemStatement(dto.getProblemStatement())
            .exampleInput(dto.getExampleInput())
            .exampleOutput(dto.getExampleOutput())
            .difficulty(Question.Difficulty.valueOf(dto.getDifficulty()))
            .topic(dto.getTopic())
            .subtopic(dto.getSubtopic())
            .sampleCode(dto.getSampleCode())
            .explanation(dto.getExplanation())
            .createdBy(createdBy)
            .isDraft(true)
            .status(Question.QuestionStatus.DRAFT)
            .build();

        Question saved = questionRepository.save(question);

        if (dto.getTestCases() != null && !dto.getTestCases().isEmpty()) {
            dto.getTestCases().forEach(tc -> saveTestCase(tc, saved.getId()));
        }

        return convertToDTO(saved);
    }

    @Transactional
    public QuestionDTO updateQuestion(UUID questionId, QuestionDTO dto) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new RuntimeException("Question not found"));

        question.setTitle(dto.getTitle());
        question.setDescription(dto.getDescription());
        question.setProblemStatement(dto.getProblemStatement());
        question.setExampleInput(dto.getExampleInput());
        question.setExampleOutput(dto.getExampleOutput());
        question.setDifficulty(Question.Difficulty.valueOf(dto.getDifficulty()));
        question.setTopic(dto.getTopic());
        question.setSubtopic(dto.getSubtopic());
        question.setSampleCode(dto.getSampleCode());
        question.setExplanation(dto.getExplanation());

        Question updated = questionRepository.save(question);
        return convertToDTO(updated);
    }

    @Transactional
    public QuestionDTO publishQuestion(UUID questionId) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new RuntimeException("Question not found"));

        question.setStatus(Question.QuestionStatus.PUBLISHED);
        question.setIsDraft(false);
        
        Question updated = questionRepository.save(question);
        return convertToDTO(updated);
    }

    public QuestionDTO getQuestion(UUID questionId) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new RuntimeException("Question not found"));
        return convertToDTO(question);
    }

    public List<QuestionDTO> getPublishedQuestions() {
        return questionRepository.findPublishedQuestions(Question.QuestionStatus.PUBLISHED)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public List<QuestionDTO> getQuestionsByTopic(String topic) {
        return questionRepository.findByTopic(topic)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    private void saveTestCase(TestCaseDTO dto, UUID questionId) {
        TestCase testCase = TestCase.builder()
            .questionId(questionId)
            .input(dto.getInput())
            .expectedOutput(dto.getExpectedOutput())
            .isVisible(dto.getIsVisible() != null ? dto.getIsVisible() : true)
            .explanation(dto.getExplanation())
            .orderNumber(dto.getOrderNumber())
            .build();

        testCaseRepository.save(testCase);
    }

    private QuestionDTO convertToDTO(Question question) {
        List<TestCase> testCases = testCaseRepository.findByQuestionId(question.getId());
        List<TestCaseDTO> testCaseDTOs = testCases.stream()
            .map(tc -> TestCaseDTO.builder()
                .id(tc.getId())
                .input(tc.getInput())
                .expectedOutput(tc.getExpectedOutput())
                .isVisible(tc.getIsVisible())
                .explanation(tc.getExplanation())
                .orderNumber(tc.getOrderNumber())
                .build())
            .collect(Collectors.toList());

        return QuestionDTO.builder()
            .id(question.getId())
            .title(question.getTitle())
            .description(question.getDescription())
            .problemStatement(question.getProblemStatement())
            .exampleInput(question.getExampleInput())
            .exampleOutput(question.getExampleOutput())
            .difficulty(question.getDifficulty().toString())
            .topic(question.getTopic())
            .subtopic(question.getSubtopic())
            .sampleCode(question.getSampleCode())
            .explanation(question.getExplanation())
            .isDraft(question.getIsDraft())
            .version(question.getVersion())
            .status(question.getStatus().toString())
            .testCases(testCaseDTOs)
            .build();
    }
}
