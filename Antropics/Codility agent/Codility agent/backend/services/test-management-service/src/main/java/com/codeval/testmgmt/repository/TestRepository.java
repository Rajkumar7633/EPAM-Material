package com.codeval.testmgmt.repository;

import com.codeval.testmgmt.entity.TestEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TestRepository extends MongoRepository<TestEntity, String> {
}
