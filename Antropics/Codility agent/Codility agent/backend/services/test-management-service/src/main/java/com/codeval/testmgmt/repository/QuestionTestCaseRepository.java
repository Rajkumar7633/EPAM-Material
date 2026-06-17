package com.codeval.testmgmt.repository;

import com.codeval.testmgmt.entity.QuestionTestCaseEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface QuestionTestCaseRepository extends MongoRepository<QuestionTestCaseEntity, String> {
  List<QuestionTestCaseEntity> findByQuestionId(String questionId);
}
