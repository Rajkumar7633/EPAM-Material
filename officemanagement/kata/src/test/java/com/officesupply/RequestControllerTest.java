package com.officesupply;

import com.officesupply.agents.RequestAgent;
import com.officesupply.controllers.RequestController;
import com.officesupply.dto.ApprovalActionDto;
import com.officesupply.dto.SubmitRequestDto;
import com.officesupply.models.SupplyRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("RequestController Tests")
public class RequestControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    @Mock private RequestAgent requestAgent;

    private UsernamePasswordAuthenticationToken empAuth;
    private UsernamePasswordAuthenticationToken adminAuth;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(new RequestController(requestAgent)).build();
        empAuth = new UsernamePasswordAuthenticationToken("emp@company.com", null,
                List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE")));
        adminAuth = new UsernamePasswordAuthenticationToken("admin@company.com", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    private SupplyRequest buildRequest(String requestId, String status) {
        SupplyRequest r = new SupplyRequest();
        r.setRequestId(requestId);
        r.setUserEmail("emp@company.com");
        r.setItemName("Pens");
        r.setQuantity(10);
        r.setStatus(status);
        r.setSubmittedAt(LocalDateTime.now());
        return r;
    }

    @Test
    @DisplayName("submitRequest: returns approved request")
    void testSubmitRequest_success() throws Exception {
        SupplyRequest approved = buildRequest("REQ-001", "APPROVED");
        when(requestAgent.submitRequest(eq("emp@company.com"), eq("Pens"), eq(10), eq("Office use")))
                .thenReturn(approved);

        SubmitRequestDto dto = new SubmitRequestDto();
        dto.setItemName("Pens");
        dto.setQuantity(10);
        dto.setRemarks("Office use");

        mockMvc.perform(post("/api/requests/submit")
                        .principal(empAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value("REQ-001"))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    @DisplayName("submitRequest: returns 400 on IllegalArgumentException")
    void testSubmitRequest_badRequest() throws Exception {
        when(requestAgent.submitRequest(anyString(), anyString(), anyInt(), any()))
                .thenThrow(new IllegalArgumentException("Item name is required"));

        SubmitRequestDto dto = new SubmitRequestDto();
        dto.setItemName("");
        dto.setQuantity(10);

        mockMvc.perform(post("/api/requests/submit")
                        .principal(empAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("getMyRequests: returns user's request history")
    void testGetMyRequests() throws Exception {
        when(requestAgent.getRequestsByUser("emp@company.com"))
                .thenReturn(List.of(buildRequest("REQ-001", "APPROVED")));

        mockMvc.perform(get("/api/requests/history")
                        .principal(empAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].requestId").value("REQ-001"));
    }

    @Test
    @DisplayName("getAllRequests: returns all requests")
    void testGetAllRequests() throws Exception {
        when(requestAgent.getAllRequests())
                .thenReturn(List.of(
                        buildRequest("REQ-001", "APPROVED"),
                        buildRequest("REQ-002", "REJECTED")));

        mockMvc.perform(get("/api/requests/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("processApproval: success")
    void testProcessApproval_success() throws Exception {
        SupplyRequest approved = buildRequest("REQ-001", "APPROVED");
        when(requestAgent.manualApprove(eq("REQ-001"), eq("emp@company.com"), eq("approve"), eq("Looks good")))
                .thenReturn(approved);

        ApprovalActionDto dto = new ApprovalActionDto();
        dto.setRequestId("REQ-001");
        dto.setAction("approve");
        dto.setReason("Looks good");

        mockMvc.perform(post("/api/requests/approve")
                        .principal(empAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    @DisplayName("processApproval: returns 400 on IllegalArgumentException")
    void testProcessApproval_notFound() throws Exception {
        when(requestAgent.manualApprove(anyString(), anyString(), anyString(), any()))
                .thenThrow(new IllegalArgumentException("Request not found"));

        ApprovalActionDto dto = new ApprovalActionDto();
        dto.setRequestId("REQ-999");
        dto.setAction("approve");

        mockMvc.perform(post("/api/requests/approve")
                        .principal(empAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("processApproval: returns 400 on IllegalStateException")
    void testProcessApproval_notPending() throws Exception {
        when(requestAgent.manualApprove(anyString(), anyString(), anyString(), any()))
                .thenThrow(new IllegalStateException("Request is not in PENDING state"));

        ApprovalActionDto dto = new ApprovalActionDto();
        dto.setRequestId("REQ-001");
        dto.setAction("approve");

        mockMvc.perform(post("/api/requests/approve")
                        .principal(empAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }
}
