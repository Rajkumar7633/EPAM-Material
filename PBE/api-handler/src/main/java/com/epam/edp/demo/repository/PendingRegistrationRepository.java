package com.epam.edp.demo.repository;

import com.epam.edp.demo.domain.PendingRegistration;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PendingRegistrationRepository extends MongoRepository<PendingRegistration, String> {

    Optional<PendingRegistration> findByEmail(String email);

    Optional<PendingRegistration> findByVerificationToken(String verificationToken);

    void deleteByEmail(String email);
}

