package com.codeval.testmgmt.repository;

import com.codeval.testmgmt.entity.CodingQuestionEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CodingQuestionRepository extends MongoRepository<CodingQuestionEntity, String> {
}
