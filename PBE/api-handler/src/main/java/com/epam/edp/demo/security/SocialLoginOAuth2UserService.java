package com.epam.edp.demo.security;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handles OAuth2 (non-OIDC) provider logins.
 * Finds or creates a local User and attaches it to the OAuth2User attributes.
 */
@Service
public class SocialLoginOAuth2UserService extends DefaultOAuth2UserService {

    private static final Logger log = LoggerFactory.getLogger(SocialLoginOAuth2UserService.class);
    public static final String ATTR_DOMAIN_USER = "__domainUser";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SocialLoginOAuth2UserService(UserRepository userRepository,
                                         PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String picture = oAuth2User.getAttribute("picture");

        User domainUser = findOrCreateUser(email, name, picture);

        // Enrich attributes with domain user
        Map<String, Object> enriched = new HashMap<>(oAuth2User.getAttributes());
        enriched.put(ATTR_DOMAIN_USER, domainUser);

        return new DefaultOAuth2User(
                oAuth2User.getAuthorities(),
                enriched,
                "email"
        );
    }

    protected User findOrCreateUser(String email, String name, String picture) {
        return userRepository.findByEmailIgnoreCase(email)
                .map(existing -> {
                    // Link Google provider to existing local account
                    existing.addProvider("GOOGLE");
                    // Update photo if not set
                    if (existing.getPhotoUrl() == null && picture != null) {
                        existing.setPhotoUrl(picture);
                    }
                    return userRepository.save(existing);
                })
                .orElseGet(() -> {
                    log.info("Creating new user from social login: {}", email);
                    String firstName = name != null ? name.split(" ")[0] : "";
                    String lastName = name != null && name.contains(" ")
                            ? name.substring(name.indexOf(' ') + 1) : "";
                    // Social login users get a random unusable password
                    String randomPassword = passwordEncoder.encode(UUID.randomUUID().toString());
                    User newUser = new User(email, randomPassword, firstName, lastName, Role.CUSTOMER);
                    newUser.setAuthProvider("GOOGLE");
                    newUser.setPhotoUrl(picture);
                    return userRepository.save(newUser);
                });
    }
}

