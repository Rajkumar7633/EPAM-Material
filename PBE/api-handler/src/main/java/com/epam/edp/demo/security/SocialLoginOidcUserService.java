package com.epam.edp.demo.security;

import com.epam.edp.demo.domain.User;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles OIDC provider logins (Google uses OIDC).
 * Delegates user find-or-create logic to SocialLoginOAuth2UserService.
 */
@Service
public class SocialLoginOidcUserService extends OidcUserService {

    private final SocialLoginOAuth2UserService oauth2UserService;

    public SocialLoginOidcUserService(SocialLoginOAuth2UserService oauth2UserService) {
        this.oauth2UserService = oauth2UserService;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);

        String email = oidcUser.getEmail();
        String name = oidcUser.getFullName();
        String picture = oidcUser.getPicture();

        User domainUser = oauth2UserService.findOrCreateUser(email, name, picture);

        // Enrich attributes with domain user
        Map<String, Object> enriched = new HashMap<>(oidcUser.getAttributes());
        enriched.put(SocialLoginOAuth2UserService.ATTR_DOMAIN_USER, domainUser);

        return new DefaultOidcUser(
                oidcUser.getAuthorities(),
                oidcUser.getIdToken(),
                oidcUser.getUserInfo()
        ) {
            private transient final Map<String, Object> enrichedAttributes = enriched;

            @Override
            public Map<String, Object> getAttributes() {
                return new java.util.HashMap<>(enrichedAttributes);
            }
        };
    }
}

