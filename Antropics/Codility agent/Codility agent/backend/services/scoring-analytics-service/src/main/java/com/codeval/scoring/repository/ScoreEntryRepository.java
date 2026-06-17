package com.codeval.scoring.repository;

import com.codeval.scoring.entity.ScoreEntryEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ScoreEntryRepository extends MongoRepository<ScoreEntryEntity, String> {
  Optional<ScoreEntryEntity> findBySessionId(String sessionId);
  List<ScoreEntryEntity> findTop100ByOrderByScoreDesc();
}
