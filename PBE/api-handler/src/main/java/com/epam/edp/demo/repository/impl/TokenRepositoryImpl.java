package com.epam.edp.demo.repository.impl;

import com.epam.edp.demo.repository.TokenRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class TokenRepositoryImpl implements TokenRepository {

    private final ConcurrentHashMap<String, String> store = new ConcurrentHashMap<>();

    @Override
    public void store(String token, String userId) {
        store.put(token, userId);
    }

    @Override
    public Optional<String> getUserId(String token) {
        return Optional.ofNullable(store.get(token));
    }

    @Override
    public void remove(String token) {
        store.remove(token);
    }
}
