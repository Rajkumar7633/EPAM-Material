package com.epam.edp.demo.security;

import com.epam.edp.demo.domain.Role;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final int BEARER_PREFIX_LENGTH = BEARER_PREFIX.length();

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            try {
                String token = normalizeBearerToken(header.substring(BEARER_PREFIX_LENGTH));
                if (jwtService.isValid(token)) {
                    UUID userId = jwtService.parseSubjectUserId(token);
                    Role role = jwtService.parseRole(token);
                    var authority = new SimpleGrantedAuthority("ROLE_" + role.name());
                    var auth = new UsernamePasswordAuthenticationToken(
                            userId.toString(),
                            null,
                            List.of(authority));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception e) {
                // Malformed / unparseable token — treat as unauthenticated.
                // The AuthenticationEntryPoint will return 401.
                SecurityContextHolder.clearContext();
                logger.trace("Could not process Bearer token: " + e.getMessage());
            }
        }
        filterChain.doFilter(request, response);
    }

    /** Swagger UI sends {@code Bearer }; users sometimes paste {@code Bearer eyJ…} again — strip duplicates. */
    private static String normalizeBearerToken(String value) {
        String t = value.trim();
        while (t.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX_LENGTH)) {
            t = t.substring(BEARER_PREFIX_LENGTH).trim();
        }
        return t;
    }
}
