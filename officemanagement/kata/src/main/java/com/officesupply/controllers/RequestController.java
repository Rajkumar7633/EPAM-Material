package com.officesupply.controllers;

import com.officesupply.agents.RequestAgent;
import com.officesupply.dto.ApprovalActionDto;
import com.officesupply.dto.SubmitRequestDto;
import com.officesupply.models.SupplyRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestAgent requestAgent;

    public RequestController(RequestAgent requestAgent) {
        this.requestAgent = requestAgent;
    }

    /** Employee: submit a new supply request (auto-processed by AI) */
    @PostMapping("/submit")
    public ResponseEntity<?> submitRequest(@RequestBody SubmitRequestDto dto,
                                           Authentication auth) {
        try {
            SupplyRequest request = requestAgent.submitRequest(
                    auth.getName(), dto.getItemName(), dto.getQuantity(), dto.getRemarks());
            return ResponseEntity.ok(request);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /** Employee: view my own request history */
    @GetMapping("/history")
    public ResponseEntity<List<SupplyRequest>> getMyRequests(Authentication auth) {
        return ResponseEntity.ok(requestAgent.getRequestsByUser(auth.getName()));
    }

    /** Admin: view ALL requests with full history */
    @GetMapping("/all")
    public ResponseEntity<List<SupplyRequest>> getAllRequests() {
        return ResponseEntity.ok(requestAgent.getAllRequests());
    }

    /** Admin: manually approve or reject a PENDING request */
    @PostMapping("/approve")
    public ResponseEntity<?> processApproval(@RequestBody ApprovalActionDto dto,
                                              Authentication auth) {
        try {
            SupplyRequest request = requestAgent.manualApprove(
                    dto.getRequestId(), auth.getName(), dto.getAction(), dto.getReason());
            return ResponseEntity.ok(request);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
