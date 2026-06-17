package com.epam.edp.demo.repository;

import com.epam.edp.demo.domain.PrivilegeType;
import com.epam.edp.demo.domain.PrivilegedEmail;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.List;

public interface PrivilegedEmailRepository extends MongoRepository<PrivilegedEmail, String> {

    Optional<PrivilegedEmail> findByEmailIgnoreCaseAndPrivilegeType(String email, PrivilegeType privilegeType);

    List<PrivilegedEmail> findByPrivilegeType(PrivilegeType privilegeType);
}
