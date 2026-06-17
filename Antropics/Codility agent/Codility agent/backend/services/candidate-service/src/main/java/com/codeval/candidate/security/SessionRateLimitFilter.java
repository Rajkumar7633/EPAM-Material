package com.codeval.candidate.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@ConditionalOnProperty(name = "rate-limit.enabled", havingValue = "true")
public class SessionRateLimitFilter extends OncePerRequestFilter {
  private static final Pattern SESSION_PATH = Pattern.compile("^/api/candidate/sessions/([^/]+)/.*$");
  private final StringRedisTemplate redisTemplate;
  private final int maxRequestsPerWindow;
  private final int windowSeconds;

  public SessionRateLimitFilter(
      StringRedisTemplate redisTemplate,
      @Value("${rate-limit.session-requests-per-window:180}") int maxRequestsPerWindow,
      @Value("${rate-limit.window-seconds:60}") int windowSeconds) {
    this.redisTemplate = redisTemplate;
    this.maxRequestsPerWindow = maxRequestsPerWindow;
    this.windowSeconds = windowSeconds;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String path = request.getRequestURI();
    Matcher matcher = SESSION_PATH.matcher(path);
    if (!matcher.matches()) {
      filterChain.doFilter(request, response);
      return;
    }

    String sessionId = matcher.group(1);
    long bucket = Instant.now().getEpochSecond() / windowSeconds;
    String key = "rl:session:" + sessionId + ":" + bucket;
    Long count = redisTemplate.opsForValue().increment(key);
    if (count != null && count == 1L) {
      redisTemplate.expire(key, windowSeconds, TimeUnit.SECONDS);
    }
    if (count != null && count > maxRequestsPerWindow) {
      response.setStatus(429);
      response.setContentType("application/json");
      response.getWriter().write("{\"message\":\"Rate limit exceeded for this test session\"}");
      return;
    }
    filterChain.doFilter(request, response);
  }
}
