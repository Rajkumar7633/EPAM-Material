package com.epam.edp.demo.security;

import com.epam.edp.demo.domain.RefreshToken;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.service.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final OAuth2Properties oauth2Properties;

    public OAuth2AuthenticationSuccessHandler(JwtService jwtService,
                                              RefreshTokenService refreshTokenService,
                                              OAuth2Properties oauth2Properties) {
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.oauth2Properties = oauth2Properties;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        User user = (User) oAuth2User.getAttributes().get(SocialLoginOAuth2UserService.ATTR_DOMAIN_USER);

        String accessToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.create(user.getId());

        String redirectUrl = UriComponentsBuilder.fromUriString(oauth2Properties.getRedirectUri())
                .queryParam("token", encode(accessToken))
                .queryParam("refreshToken", encode(refreshToken.getToken()))
                .queryParam("role", encode(user.getRole().name()))
                .queryParam("userName", encode(user.fullName()))
                .queryParam("email", encode(user.getEmail()))
                .build(true)
                .toUriString();

        response.sendRedirect(redirectUrl);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}

