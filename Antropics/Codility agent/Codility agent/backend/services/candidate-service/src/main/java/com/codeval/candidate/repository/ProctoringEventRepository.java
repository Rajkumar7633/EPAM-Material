package com.codeval.candidate.repository;

import com.codeval.candidate.entity.ProctoringEventEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProctoringEventRepository extends MongoRepository<ProctoringEventEntity, String> {
  List<ProctoringEventEntity> findTop100ByOrderByCreatedAtDesc();
  List<ProctoringEventEntity> findBySessionIdOrderByCreatedAtDesc(String sessionId);
}
