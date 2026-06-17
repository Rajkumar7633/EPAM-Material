package com.codeval.candidate.repository;

import com.codeval.candidate.entity.CandidateEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CandidateRepository extends MongoRepository<CandidateEntity, String> {
}
