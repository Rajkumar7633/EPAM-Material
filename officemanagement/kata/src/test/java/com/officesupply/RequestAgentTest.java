package com.officesupply;

import com.officesupply.agents.*;
import com.officesupply.models.SupplyRequest;
import com.officesupply.repositories.SupplyRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class RequestAgentTest {

    @Mock private SupplyRequestRepository supplyRequestRepository;
    @Mock private InventoryAgent inventoryAgent;
    @Mock private ApprovalAgent approvalAgent;
    @Mock private NotificationAgent notificationAgent;
    @Mock private AuditAgent auditAgent;

    @InjectMocks
    private RequestAgent requestAgent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(supplyRequestRepository.save(any(SupplyRequest.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        doNothing().when(auditAgent).logAction(anyString(), anyString(), anyString());
        doNothing().when(notificationAgent).notifyUser(anyString(), anyString(), anyString(), any());
    }

    @Test
    void testSubmitRequest_staysPendingForAdminReview() {
        when(inventoryAgent.checkStock("Pens")).thenReturn(100);
        when(approvalAgent.processApproval(anyString(), eq(100), eq(10), eq("Pens"), anyString()))
                .thenReturn(Map.of("decision", "approved", "reason", "Stock available", "confidence", 92));

        SupplyRequest result = requestAgent.submitRequest("emp@company.com", "Pens", 10, "For office use");

        assertEquals("PENDING", result.getStatus());
        assertEquals("Pens", result.getItemName());
        assertEquals(10, result.getQuantity());
        assertEquals("emp@company.com", result.getUserEmail());
        verify(inventoryAgent, never()).deductStock(anyString(), anyInt());
        verify(notificationAgent).notifyUser(anyString(), anyString(), eq("submitted"), anyString());
        verify(auditAgent).logAction(eq("AI_RECOMMENDATION"), eq("AI_AGENT"), contains("approved"));
    }

    @Test
    void testSubmitRequest_aiRecommendationLogged() {
        when(inventoryAgent.checkStock("Notebooks")).thenReturn(5);
        when(approvalAgent.processApproval(anyString(), eq(5), eq(50), eq("Notebooks"), anyString()))
                .thenReturn(Map.of("decision", "rejected", "reason", "Insufficient stock", "confidence", 100));

        SupplyRequest result = requestAgent.submitRequest("emp@company.com", "Notebooks", 50, null);

        assertEquals("PENDING", result.getStatus());
        assertNull(result.getRejectionReason());
        verify(inventoryAgent, never()).deductStock(anyString(), anyInt());
        verify(notificationAgent).notifyUser(anyString(), anyString(), eq("submitted"), anyString());
        verify(auditAgent).logAction(eq("AI_RECOMMENDATION"), eq("AI_AGENT"), contains("rejected"));
    }

    @Test
    void testSubmitRequest_blankItemName_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () ->
                requestAgent.submitRequest("emp@company.com", "", 10, null));
    }

    @Test
    void testSubmitRequest_zeroQuantity_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () ->
                requestAgent.submitRequest("emp@company.com", "Pens", 0, null));
    }

    @Test
    void testSubmitRequest_negativeQuantity_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () ->
                requestAgent.submitRequest("emp@company.com", "Pens", -5, null));
    }

    @Test
    void testSubmitRequest_aiFailure_staysPendingGracefully() {
        when(inventoryAgent.checkStock("Pens")).thenReturn(100);
        when(approvalAgent.processApproval(anyString(), anyInt(), anyInt(), anyString(), anyString()))
                .thenThrow(new RuntimeException("DIAL unavailable"));

        SupplyRequest result = requestAgent.submitRequest("emp@company.com", "Pens", 10, null);

        assertEquals("PENDING", result.getStatus());
        verify(auditAgent).logAction(eq("AI_RECOMMENDATION_FAILED"), eq("AI_AGENT"), contains("DIAL unavailable"));
    }

    @Test
    void testSubmitRequest_generatesUniqueRequestId() {
        when(inventoryAgent.checkStock(anyString())).thenReturn(100);
        when(approvalAgent.processApproval(anyString(), anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(Map.of("decision", "approved", "reason", "OK", "confidence", 90));

        SupplyRequest r1 = requestAgent.submitRequest("emp@company.com", "Pens", 5, null);
        SupplyRequest r2 = requestAgent.submitRequest("emp@company.com", "Pens", 5, null);

        assertNotEquals(r1.getRequestId(), r2.getRequestId());
        assertTrue(r1.getRequestId().startsWith("REQ-"));
        assertEquals("PENDING", r1.getStatus());
        assertEquals("PENDING", r2.getStatus());
    }

    // ========== getRequestsByUser TESTS ==========

    @Test
    void testGetRequestsByUser_returnsList() {
        SupplyRequest req = new SupplyRequest();
        req.setRequestId("REQ-001");
        req.setUserEmail("emp@company.com");
        when(supplyRequestRepository.findByUserEmailOrderBySubmittedAtDesc("emp@company.com"))
                .thenReturn(List.of(req));

        List<SupplyRequest> result = requestAgent.getRequestsByUser("emp@company.com");

        assertEquals(1, result.size());
        assertEquals("REQ-001", result.get(0).getRequestId());
    }

    // ========== getAllRequests TESTS ==========

    @Test
    void testGetAllRequests_returnsList() {
        SupplyRequest r1 = new SupplyRequest();
        r1.setRequestId("REQ-001");
        SupplyRequest r2 = new SupplyRequest();
        r2.setRequestId("REQ-002");
        when(supplyRequestRepository.findAllByOrderBySubmittedAtDesc())
                .thenReturn(List.of(r1, r2));

        List<SupplyRequest> result = requestAgent.getAllRequests();

        assertEquals(2, result.size());
    }

    // ========== manualApprove TESTS ==========

    @Test
    void testManualApprove_approve_success() {
        SupplyRequest pending = new SupplyRequest();
        pending.setRequestId("REQ-001");
        pending.setUserEmail("emp@company.com");
        pending.setItemName("Pens");
        pending.setQuantity(10);
        pending.setStatus("PENDING");
        pending.setSubmittedAt(LocalDateTime.now());

        when(supplyRequestRepository.findByRequestId("REQ-001")).thenReturn(Optional.of(pending));
        when(inventoryAgent.checkStock("Pens")).thenReturn(100);
        when(inventoryAgent.deductStock("Pens", 10)).thenReturn(true);
        when(supplyRequestRepository.save(any(SupplyRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        SupplyRequest result = requestAgent.manualApprove("REQ-001", "admin@company.com", "approve", "Looks good");

        assertEquals("APPROVED", result.getStatus());
        verify(inventoryAgent).deductStock("Pens", 10);
        verify(notificationAgent).notifyUser(eq("emp@company.com"), eq("REQ-001"), eq("approved"), isNull());
    }

    @Test
    void testManualApprove_reject_success() {
        SupplyRequest pending = new SupplyRequest();
        pending.setRequestId("REQ-002");
        pending.setUserEmail("emp@company.com");
        pending.setItemName("Notebooks");
        pending.setQuantity(50);
        pending.setStatus("PENDING");
        pending.setSubmittedAt(LocalDateTime.now());

        when(supplyRequestRepository.findByRequestId("REQ-002")).thenReturn(Optional.of(pending));
        when(supplyRequestRepository.save(any(SupplyRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        SupplyRequest result = requestAgent.manualApprove("REQ-002", "admin@company.com", "reject", "Budget exceeded");

        assertEquals("REJECTED", result.getStatus());
        assertEquals("Budget exceeded", result.getRejectionReason());
        verify(inventoryAgent, never()).deductStock(anyString(), anyInt());
    }

    @Test
    void testManualApprove_reject_nullReason_usesDefault() {
        SupplyRequest pending = new SupplyRequest();
        pending.setRequestId("REQ-003");
        pending.setUserEmail("emp@company.com");
        pending.setItemName("Pens");
        pending.setQuantity(5);
        pending.setStatus("PENDING");
        pending.setSubmittedAt(LocalDateTime.now());

        when(supplyRequestRepository.findByRequestId("REQ-003")).thenReturn(Optional.of(pending));
        when(supplyRequestRepository.save(any(SupplyRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        SupplyRequest result = requestAgent.manualApprove("REQ-003", "admin@company.com", "reject", null);

        assertEquals("REJECTED", result.getStatus());
        assertEquals("Rejected by admin", result.getRejectionReason());
    }

    @Test
    void testManualApprove_requestNotFound_throwsException() {
        when(supplyRequestRepository.findByRequestId("REQ-999")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                requestAgent.manualApprove("REQ-999", "admin@company.com", "approve", null));
    }

    @Test
    void testManualApprove_notPending_throwsException() {
        SupplyRequest approved = new SupplyRequest();
        approved.setRequestId("REQ-001");
        approved.setStatus("APPROVED");

        when(supplyRequestRepository.findByRequestId("REQ-001")).thenReturn(Optional.of(approved));

        assertThrows(IllegalStateException.class, () ->
                requestAgent.manualApprove("REQ-001", "admin@company.com", "approve", null));
    }

    @Test
    void testManualApprove_insufficientStock_throwsException() {
        SupplyRequest pending = new SupplyRequest();
        pending.setRequestId("REQ-004");
        pending.setUserEmail("emp@company.com");
        pending.setItemName("Pens");
        pending.setQuantity(100);
        pending.setStatus("PENDING");
        pending.setSubmittedAt(LocalDateTime.now());

        when(supplyRequestRepository.findByRequestId("REQ-004")).thenReturn(Optional.of(pending));
        when(inventoryAgent.checkStock("Pens")).thenReturn(5);

        assertThrows(IllegalStateException.class, () ->
                requestAgent.manualApprove("REQ-004", "admin@company.com", "approve", null));
    }

    @Test
    void testSubmitRequest_nullItemName_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () ->
                requestAgent.submitRequest("emp@company.com", null, 10, null));
    }
}
