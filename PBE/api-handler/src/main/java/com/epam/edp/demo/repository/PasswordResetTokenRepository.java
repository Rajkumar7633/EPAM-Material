package com.epam.edp.demo.repository;

import com.epam.edp.demo.domain.PasswordResetToken;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends MongoRepository<PasswordResetToken, String> {

    Optional<PasswordResetToken> findByToken(String token);  // Find by reset token

    void deleteByEmail(String email);  // Delete any existing tokens for this email
}

