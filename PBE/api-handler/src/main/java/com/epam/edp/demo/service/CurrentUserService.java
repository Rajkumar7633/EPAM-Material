package com.epam.edp.demo.service;

import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.MeResponse;
import com.epam.edp.demo.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public MeResponse currentProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof String idStr)) {
            throw new IllegalStateException("Unauthenticated");
        }
        UUID userId = UUID.fromString(idStr);
        User user = userRepository.findById(idStr)
                .orElseThrow(() -> new IllegalStateException("User not found"));
        return new MeResponse(
                userId,
                user.getEmail(),
                user.fullName(),
                user.getRole().name(),
                user.isMustChangePassword());
    }
}
