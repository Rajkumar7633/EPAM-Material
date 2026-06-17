package com.myapp.repository;

import com.myapp.model.User;

import java.util.Optional;

public interface UserRepository {
    Optional<User> findById(Long id);

    boolean existsByEmail(String email);

    User save(User user);
}

