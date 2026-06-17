package com.codeval.gateway;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The gateway has no HTML UI — browsers hitting "/" alone see JSON instead of a 404 Whitelabel page.
 * Real apps run on Next.js (candidate :3000, admin :3001); this service only proxies /api/**.
 */
@RestController
public class GatewayRootController {

  @GetMapping(value = "/", produces = MediaType.APPLICATION_JSON_VALUE)
  public Mono<Map<String, Object>> root() {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("service", "codeval-api-gateway");
    body.put(
        "message",
        "This port exposes REST APIs under /api/*. Open the web UIs on other ports — not here.");
    body.put("candidateUi", "http://localhost:3000");
    body.put("adminUi", "http://localhost:3001");
    body.put("examples", Map.of(
            "authHealth", "/api/auth/health",
            "candidateHealth", "/api/candidate/health",
            "testMgmtHealth", "/api/test-management/health"));
    return Mono.just(body);
  }
}
