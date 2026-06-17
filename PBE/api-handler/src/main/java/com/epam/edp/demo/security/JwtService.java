package com.epam.edp.demo.security;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    public static final String CLAIM_ROLE = "role";

    private final JwtProperties jwtProperties;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    public String generateToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtProperties.getExpirationMs());
        return Jwts.builder()
                .subject(user.getId())
                .claim("email", user.getEmail())
                .claim(CLAIM_ROLE, user.getRole().name())
                .claim("name", user.fullName())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey())
                .compact();
    }

    public UUID parseSubjectUserId(String token) {
        String sub = parseAllClaims(token).getSubject();
        return UUID.fromString(sub);
    }

    public Role parseRole(String token) {
        String r = parseAllClaims(token).get(CLAIM_ROLE, String.class);
        return Role.valueOf(r);
    }

    public boolean isValid(String token) {
        try {
            parseAllClaims(token);
            return true;
        } catch (JwtException e) {
            log.trace("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    private Claims parseAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey signingKey() {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
