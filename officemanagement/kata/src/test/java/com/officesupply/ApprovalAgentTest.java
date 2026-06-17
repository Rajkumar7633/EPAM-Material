package com.officesupply;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.officesupply.agents.ApprovalAgent;
import com.officesupply.agents.AuditAgent;
import com.officesupply.repositories.SupplyRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ApprovalAgentTest {

    @Mock
    private SupplyRequestRepository supplyRequestRepository;
    @Mock
    private AuditAgent auditAgent;
    @Mock
    private RestTemplate restTemplate;

    private ApprovalAgent approvalAgent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        approvalAgent = new ApprovalAgent(
                supplyRequestRepository, auditAgent, restTemplate, new ObjectMapper());
        ReflectionTestUtils.setField(approvalAgent, "apiKey", "test-api-key");
        ReflectionTestUtils.setField(approvalAgent, "endpoint", "http://mock-epam-dial");

        when(supplyRequestRepository.countApprovedByItemName(anyString())).thenReturn(2L);
        when(supplyRequestRepository.sumApprovedQuantityByItemName(anyString())).thenReturn(20L);
        doNothing().when(auditAgent).logAction(anyString(), anyString(), anyString());
    }

    @Test
    void testProcessApproval_fallsBackToRuleEngine_whenDialFails() {
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(), eq(String.class)))
                .thenThrow(new RuntimeException("Connection refused - EPAM DIAL unavailable"));

        Map<String, Object> result = approvalAgent.processApproval(
                "REQ-TEST01", 100, 10, "Pens", "emp@company.com");

        assertNotNull(result);
        assertEquals("approved", result.get("decision"));
        assertEquals("RULE_ENGINE", result.get("source"));
    }

    @Test
    void testRuleEngine_approvesWhenStockSufficient() {
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(), eq(String.class)))
                .thenThrow(new RuntimeException("API unavailable"));

        Map<String, Object> result = approvalAgent.processApproval(
                "REQ-TEST02", 100, 10, "Notebooks", "emp@company.com");

        assertEquals("approved", result.get("decision"));
    }

    @Test
    void testRuleEngine_rejectsWhenInsufficientStock() {
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(), eq(String.class)))
                .thenThrow(new RuntimeException("API unavailable"));

        Map<String, Object> result = approvalAgent.processApproval(
                "REQ-TEST03", 5, 50, "Notebooks", "emp@company.com");

        assertEquals("rejected", result.get("decision"));
        assertTrue(result.get("reason").toString().contains("Insufficient"));
    }

    @Test
    void testRuleEngine_rejectsWhenExceeds80PercentOfStock() {
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(), eq(String.class)))
                .thenThrow(new RuntimeException("API unavailable"));

        Map<String, Object> result = approvalAgent.processApproval(
                "REQ-TEST04", 100, 90, "Pens", "emp@company.com");

        assertEquals("rejected", result.get("decision"));
        assertTrue(result.get("reason").toString().contains("80%"));
    }

    @Test
    void testProcessApproval_usesEpamDialWhenAvailable() throws Exception {
        String dialResponse = """
                {
                  "choices": [
                    {
                      "message": {
                        "role": "assistant",
                        "content": "{\\"decision\\":\\"approved\\",\\"confidence\\":92,\\"reason\\":\\"Stock available\\"}"
                      }
                    }
                  ]
                }
                """;

        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(), eq(String.class)))
                .thenReturn(new ResponseEntity<>(dialResponse, HttpStatus.OK));

        Map<String, Object> result = approvalAgent.processApproval(
                "REQ-TEST05", 100, 10, "Pens", "emp@company.com");

        assertEquals("approved", result.get("decision"));
        assertEquals(92, result.get("confidence"));
        assertEquals("EPAM_AI_DIAL", result.get("source"));
    }

    @Test
    void testProcessApproval_nullCounters_handledGracefully() {
        when(supplyRequestRepository.countApprovedByItemName(anyString())).thenReturn(null);
        when(supplyRequestRepository.sumApprovedQuantityByItemName(anyString())).thenReturn(null);
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(), eq(String.class)))
                .thenThrow(new RuntimeException("API unavailable"));

        Map<String, Object> result = approvalAgent.processApproval(
                "REQ-NULL", 100, 10, "Pens", "emp@company.com");

        assertNotNull(result);
        assertEquals("approved", result.get("decision"));
    }

    @Test
    void testProcessApproval_dialSuccess_withNullCounters() throws Exception {
        when(supplyRequestRepository.countApprovedByItemName(anyString())).thenReturn(null);
        when(supplyRequestRepository.sumApprovedQuantityByItemName(anyString())).thenReturn(null);

        String dialResponse = """
                {
                  "choices": [
                    {
                      "message": {
                        "role": "assistant",
                        "content": "{\\"decision\\":\\"approved\\",\\"confidence\\":90,\\"reason\\":\\"OK\\"}"
                      }
                    }
                  ]
                }
                """;

        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(), eq(String.class)))
                .thenReturn(new ResponseEntity<>(dialResponse, HttpStatus.OK));

        Map<String, Object> result = approvalAgent.processApproval(
                "REQ-NC", 100, 10, "Pens", "emp@company.com");

        assertEquals("approved", result.get("decision"));
        assertEquals("EPAM_AI_DIAL", result.get("source"));
    }

    @Test
    void testRuleEngine_bulkRequestOver50Units() {
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(), eq(String.class)))
                .thenThrow(new RuntimeException("API unavailable"));

        // 51 units with 100 stock → exceeds 80% threshold (51 > 80)
        Map<String, Object> result = approvalAgent.processApproval(
                "REQ-BULK", 100, 85, "Paper", "emp@company.com");

        assertEquals("rejected", result.get("decision"));
        assertTrue(result.get("reason").toString().contains("80%"));
    }

    @Test
    void testProcessApproval_nonSuccessStatusCode_fallsBackToRules() {
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(), eq(String.class)))
                .thenReturn(new ResponseEntity<>("Error", HttpStatus.INTERNAL_SERVER_ERROR));

        Map<String, Object> result = approvalAgent.processApproval(
                "REQ-ERR", 100, 10, "Pens", "emp@company.com");

        assertNotNull(result);
        assertEquals("approved", result.get("decision"));
        assertEquals("RULE_ENGINE", result.get("source"));
    }
}
