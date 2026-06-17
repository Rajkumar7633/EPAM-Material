package com.codeval.scoring.repository;

import com.codeval.scoring.entity.DeadLetterEventEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DeadLetterEventRepository extends MongoRepository<DeadLetterEventEntity, String> {
}
