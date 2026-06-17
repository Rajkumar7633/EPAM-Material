package com.officesupply.agents;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.officesupply.repositories.SupplyRequestRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 🤖 ApprovalAgent — EPAM AI DIAL Integration
 *
 * Primary:  EPAM AI DIAL (GPT-4o Mini) for intelligent, context-aware decisions
 * Fallback: Rule-based engine when API is unavailable
 *
 * DIAL ENDPOINT: https://ai-proxy.lab.epam.com/openai/deployments/
 *                gpt-4o-mini-2024-07-18/chat/completions?api-version=2024-02-01
 */
@Component
public class ApprovalAgent {

    private final SupplyRequestRepository supplyRequestRepository;
    private final AuditAgent auditAgent;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${epam.dial.api-key}")
    private String apiKey;

    @Value("${epam.dial.endpoint}")
    private String endpoint;

    public ApprovalAgent(SupplyRequestRepository supplyRequestRepository,
                         AuditAgent auditAgent,
                         RestTemplate restTemplate,
                         ObjectMapper objectMapper) {
        this.supplyRequestRepository = supplyRequestRepository;
        this.auditAgent = auditAgent;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> processApproval(String requestId, int availableStock,
                                                int requestedQuantity, String itemName,
                                                String userEmail) {
        System.out.println("🤖 ApprovalAgent triggered for: " + requestId);
        try {
            return epamDialApproval(requestId, availableStock, requestedQuantity, itemName, userEmail);
        } catch (Exception e) {
            System.err.println("⚠️ EPAM AI DIAL failed: " + e.getMessage());
            System.out.println("🔄 Falling back to rule-based engine...");
            return ruleBasedApproval(requestId, availableStock, requestedQuantity, itemName);
        }
    }

    private Map<String, Object> epamDialApproval(String requestId, int availableStock,
                                                   int requestedQuantity, String itemName,
                                                   String userEmail) throws Exception {
        Long approvedCount = supplyRequestRepository.countApprovedByItemName(itemName);
        Long totalApprovedQty = supplyRequestRepository.sumApprovedQuantityByItemName(itemName);

        String prompt = buildPrompt(requestId, itemName, requestedQuantity, availableStock,
                approvedCount, totalApprovedQty);

        String responseBody = callEpamDialAPI(prompt);
        return parseAIResponse(responseBody, requestId);
    }

    private String buildPrompt(String requestId, String itemName, int requestedQuantity,
                                int availableStock, Long approvedCount, Long totalApprovedQty) {
        return String.format("""
                You are an intelligent office supply approval agent.

                Analyze this supply request and make a decision:

                REQUEST DETAILS:
                - Request ID: %s
                - Item Name: %s
                - Requested Quantity: %d units
                - Available Stock: %d units

                HISTORICAL DATA:
                - Times this item was approved before: %d
                - Total quantity approved historically: %d units

                DECISION RULES:
                1. REJECT if available stock < requested quantity
                2. REJECT if requested quantity > 80%% of available stock (conserve stock)
                3. APPROVE if stock is sufficient and request is reasonable
                4. Flag BULK requests (>50 units) with lower confidence
                5. Consider historical usage patterns

                Respond ONLY with this exact JSON on one line, no other text:
                {"decision": "approved", "confidence": 92, "reason": "Brief explanation"}
                """,
                requestId, itemName, requestedQuantity, availableStock,
                approvedCount != null ? approvedCount : 0L,
                totalApprovedQty != null ? totalApprovedQty : 0L);
    }

    private String callEpamDialAPI(String prompt) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Api-Key", apiKey);

        Map<String, Object> body = new HashMap<>();
        body.put("temperature", 0);
        body.put("messages", List.of(Map.of("role", "user", "content", prompt)));

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                endpoint, HttpMethod.POST, request, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("EPAM AI DIAL returned: " + response.getStatusCode());
        }
        return response.getBody();
    }

    private Map<String, Object> parseAIResponse(String responseBody, String requestId) throws Exception {
        // OpenAI-format response: choices[0].message.content contains the JSON decision
        JsonNode root = objectMapper.readTree(responseBody);
        String content = root.path("choices").get(0).path("message").path("content").asText();

        // Parse the AI's JSON decision
        JsonNode decisionNode = objectMapper.readTree(content.trim());
        String decision = decisionNode.path("decision").asText("rejected");
        int confidence = decisionNode.path("confidence").asInt(0);
        String reason = decisionNode.path("reason").asText("No reason provided");

        auditAgent.logAction("AI_DECISION", "EPAM_AI_DIAL",
                "Request " + requestId + ": " + decision + " (" + confidence + "%) - " + reason);

        Map<String, Object> result = new HashMap<>();
        result.put("decision", decision);
        result.put("confidence", confidence);
        result.put("reason", reason);
        result.put("source", "EPAM_AI_DIAL");
        return result;
    }

    private Map<String, Object> ruleBasedApproval(String requestId, int availableStock,
                                                    int requestedQuantity, String itemName) {
        String decision;
        String reason;

        if (availableStock < requestedQuantity) {
            decision = "rejected";
            reason = "Insufficient stock: available=" + availableStock + ", requested=" + requestedQuantity;
        } else if (requestedQuantity > availableStock * 0.8) {
            decision = "rejected";
            reason = "Request exceeds 80% of available stock (conservation policy). Available: "
                    + availableStock + ", requested: " + requestedQuantity;
        } else {
            decision = "approved";
            reason = "Stock available: " + availableStock + " units, requested: " + requestedQuantity;
        }

        auditAgent.logAction("RULE_DECISION", "RULE_ENGINE",
                "Request " + requestId + ": " + decision + " - " + reason);

        Map<String, Object> result = new HashMap<>();
        result.put("decision", decision);
        result.put("confidence", 100);
        result.put("reason", reason);
        result.put("source", "RULE_ENGINE");
        return result;
    }
}
