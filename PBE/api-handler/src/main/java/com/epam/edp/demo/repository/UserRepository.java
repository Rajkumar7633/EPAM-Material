package com.epam.edp.demo.repository;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findByRole(Role role);

    List<User> findByRoleAndEmailIn(Role role, List<String> emails);
}
