package com.codeval.candidate.repository;

import com.codeval.candidate.entity.CandidateSessionEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CandidateSessionRepository extends MongoRepository<CandidateSessionEntity, String> {
}
