package com.codeval.testmgmt.service;

import com.codeval.testmgmt.dto.CreateTestRequest;
import com.codeval.testmgmt.dto.CandidateQuestionView;
import com.codeval.testmgmt.dto.CreateQuestionRequest;
import com.codeval.testmgmt.entity.CodingQuestionEntity;
import com.codeval.testmgmt.entity.QuestionTestCaseEntity;
import com.codeval.testmgmt.entity.TestEntity;
import com.codeval.testmgmt.entity.TestStatus;
import com.codeval.testmgmt.repository.CodingQuestionRepository;
import com.codeval.testmgmt.repository.QuestionTestCaseRepository;
import com.codeval.testmgmt.repository.TestRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class TestManagementService {
  private final TestRepository testRepository;
  private final CodingQuestionRepository codingQuestionRepository;
  private final QuestionTestCaseRepository questionTestCaseRepository;

  public TestManagementService(
      TestRepository testRepository,
      CodingQuestionRepository codingQuestionRepository,
      QuestionTestCaseRepository questionTestCaseRepository) {
    this.testRepository = testRepository;
    this.codingQuestionRepository = codingQuestionRepository;
    this.questionTestCaseRepository = questionTestCaseRepository;
  }

  public TestEntity create(CreateTestRequest request) {
    TestEntity test = new TestEntity();
    test.setTitle(request.title());
    test.setStatus(TestStatus.DRAFT);
    return testRepository.save(test);
  }

  public List<TestEntity> list() {
    return testRepository.findAll();
  }

  public CodingQuestionEntity createQuestion(CreateQuestionRequest request) {
    CodingQuestionEntity question = new CodingQuestionEntity();
    question.setTitle(request.title());
    question.setStatement(request.statement());
    question.setLanguages(String.join(",", request.languages()));
    CodingQuestionEntity saved = codingQuestionRepository.save(question);

    for (CreateQuestionRequest.TestCaseInput tc : request.testCases()) {
      QuestionTestCaseEntity testCase = new QuestionTestCaseEntity();
      testCase.setQuestionId(saved.getId());
      testCase.setInputData(tc.inputData());
      testCase.setExpectedOutput(tc.expectedOutput());
      testCase.setHiddenCase(tc.hiddenCase());
      questionTestCaseRepository.save(testCase);
    }
    return saved;
  }

  public CandidateQuestionView getQuestionForCandidate(String questionId) {
    CodingQuestionEntity question = codingQuestionRepository.findById(questionId)
        .orElseThrow(() -> new IllegalArgumentException("Question not found"));
    List<QuestionTestCaseEntity> testCases = questionTestCaseRepository.findByQuestionId(questionId);
    List<CandidateQuestionView.VisibleTestCase> visible = testCases.stream()
        .filter(tc -> !tc.isHiddenCase())
        .map(tc -> new CandidateQuestionView.VisibleTestCase(tc.getInputData(), tc.getExpectedOutput()))
        .toList();
    int hiddenCount = (int) testCases.stream().filter(QuestionTestCaseEntity::isHiddenCase).count();

    return new CandidateQuestionView(
        question.getId(),
        question.getTitle(),
        question.getStatement(),
        Arrays.stream(question.getLanguages().split(",")).map(String::trim).toList(),
        visible,
        hiddenCount
    );
  }
}
