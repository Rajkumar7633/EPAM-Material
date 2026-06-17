package com.epam.edp.demo.repository;

import java.util.Optional;

public interface TokenRepository {
    void store(String token, String userId);
    Optional<String> getUserId(String token);
    void remove(String token);
}
