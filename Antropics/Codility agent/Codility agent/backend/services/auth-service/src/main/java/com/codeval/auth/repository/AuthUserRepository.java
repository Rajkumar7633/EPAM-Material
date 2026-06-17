package com.codeval.auth.repository;

import com.codeval.auth.entity.AuthUserEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface AuthUserRepository extends MongoRepository<AuthUserEntity, String> {
  Optional<AuthUserEntity> findByEmail(String email);
}
