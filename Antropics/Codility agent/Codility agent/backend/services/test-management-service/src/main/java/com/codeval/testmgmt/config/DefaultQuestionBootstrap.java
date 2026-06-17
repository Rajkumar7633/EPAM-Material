package com.codeval.testmgmt.config;

import com.codeval.testmgmt.entity.CodingQuestionEntity;
import com.codeval.testmgmt.entity.QuestionTestCaseEntity;
import com.codeval.testmgmt.repository.CodingQuestionRepository;
import com.codeval.testmgmt.repository.QuestionTestCaseRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Ensures question id "1" exists for local/dev flows where candidate sessions default to questionId=1.
 */
@Component
@Order(0)
public class DefaultQuestionBootstrap implements ApplicationRunner {
  static final String DEFAULT_QUESTION_ID = "1";

  private final CodingQuestionRepository codingQuestionRepository;
  private final QuestionTestCaseRepository questionTestCaseRepository;

  public DefaultQuestionBootstrap(
      CodingQuestionRepository codingQuestionRepository,
      QuestionTestCaseRepository questionTestCaseRepository) {
    this.codingQuestionRepository = codingQuestionRepository;
    this.questionTestCaseRepository = questionTestCaseRepository;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (codingQuestionRepository.existsById(DEFAULT_QUESTION_ID)) {
      return;
    }
    CodingQuestionEntity q = new CodingQuestionEntity();
    q.setId(DEFAULT_QUESTION_ID);
    q.setTitle("Sum two integers");
    q.setStatement(
        "Read two integers from standard input and print their sum.\n\n"
            + "Input: two integers separated by whitespace.\n"
            + "Output: a single integer.");
    q.setLanguages("java,python");
    codingQuestionRepository.save(q);

    QuestionTestCaseEntity visible = new QuestionTestCaseEntity();
    visible.setQuestionId(DEFAULT_QUESTION_ID);
    visible.setInputData("1 2");
    visible.setExpectedOutput("3");
    visible.setHiddenCase(false);
    questionTestCaseRepository.save(visible);

    QuestionTestCaseEntity hidden = new QuestionTestCaseEntity();
    hidden.setQuestionId(DEFAULT_QUESTION_ID);
    hidden.setInputData("10 20");
    hidden.setExpectedOutput("30");
    hidden.setHiddenCase(true);
    questionTestCaseRepository.save(hidden);
  }
}
