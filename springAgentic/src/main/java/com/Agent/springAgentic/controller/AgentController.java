package com.Agent.springAgentic.controller;

import com.Agent.springAgentic.workflow.RoutingWorkflow;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/agent")
public class AgentController {

    private final RoutingWorkflow routingWorkflow;

    public AgentController(RoutingWorkflow routingWorkflow) {
        this.routingWorkflow = routingWorkflow;
    }

    /**
     * Main Agent endpoint
     * Accepts plain text input and returns AI-generated response
     */
    @PostMapping(
            consumes = MediaType.TEXT_PLAIN_VALUE,
            produces = MediaType.TEXT_PLAIN_VALUE
    )
    public ResponseEntity<String> execute(@RequestBody String input) {

        if (input == null || input.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Input cannot be empty");
        }

        String result = routingWorkflow.route(input);
        return ResponseEntity.ok(result);
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "UP",
                "service", "Spring Agentic AI"
        );
    }

    /**
     * Quick test info endpoint
     */
    @GetMapping("/test")
    public Map<String, Object> test() {
        return Map.of(
                "endpoint", "/agent",
                "method", "POST",
                "contentType", "text/plain",
                "curl",
                "curl -X POST http://localhost:8080/agent -H \"Content-Type: text/plain\" -d \"Build and deploy pipeline\""
        );
    }
}
