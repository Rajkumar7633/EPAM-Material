package com.officesupply.agents;
import com.officesupply.models.SupplyRequest;
import com.officesupply.repositories.SupplyRequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class RequestAgent {

    private final SupplyRequestRepository supplyRequestRepository;
    private final InventoryAgent inventoryAgent;
    private final ApprovalAgent approvalAgent;
    private final NotificationAgent notificationAgent;
    private final AuditAgent auditAgent;

    public RequestAgent(SupplyRequestRepository supplyRequestRepository,
                        InventoryAgent inventoryAgent,
                        ApprovalAgent approvalAgent,
                        NotificationAgent notificationAgent,
                        AuditAgent auditAgent) {
        this.supplyRequestRepository = supplyRequestRepository;
        this.inventoryAgent = inventoryAgent;
        this.approvalAgent = approvalAgent;
        this.notificationAgent = notificationAgent;
        this.auditAgent = auditAgent;
    }

    public SupplyRequest submitRequest(String userEmail, String itemName, int quantity, String remarks) {
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name is required");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        String requestId = "REQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        SupplyRequest request = new SupplyRequest();
        request.setRequestId(requestId);
        request.setUserEmail(userEmail);
        request.setItemName(itemName);
        request.setQuantity(quantity);
        request.setRemarks(remarks);
        request.setStatus("PENDING");
        request.setSubmittedAt(LocalDateTime.now());
        supplyRequestRepository.save(request);

        auditAgent.logAction("REQUEST_SUBMITTED", userEmail,
                requestId + ": " + quantity + "x " + itemName);

        int availableStock = inventoryAgent.checkStock(itemName);

        Map<String, Object> approval = approvalAgent.processApproval(
                requestId, availableStock, quantity, itemName, userEmail);

        String decision = (String) approval.get("decision");
        String reason = (String) approval.get("reason");

        if ("approved".equalsIgnoreCase(decision)) {
            inventoryAgent.deductStock(itemName, quantity);
            request.setStatus("APPROVED");
            auditAgent.logAction("REQUEST_APPROVED", "AI_AGENT", requestId);
        } else {
            request.setStatus("REJECTED");
            request.setRejectionReason(reason);
            auditAgent.logAction("REQUEST_REJECTED", "AI_AGENT", requestId + ": " + reason);
        }

        request.setResolvedAt(LocalDateTime.now());
        supplyRequestRepository.save(request);
        notificationAgent.notifyUser(userEmail, requestId, decision, reason);

        return request;
    }

    public List<SupplyRequest> getRequestsByUser(String userEmail) {
        return supplyRequestRepository.findByUserEmailOrderBySubmittedAtDesc(userEmail);
    }

    public List<SupplyRequest> getAllRequests() {
        return supplyRequestRepository.findAllByOrderBySubmittedAtDesc();
    }

    public SupplyRequest manualApprove(String requestId, String adminEmail,
                                        String action, String reason) {
        SupplyRequest request = supplyRequestRepository.findByRequestId(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found: " + requestId));

        if (!"PENDING".equals(request.getStatus())) {
            throw new IllegalStateException("Request is not in PENDING state");
        }

        if ("approve".equalsIgnoreCase(action)) {
            int stock = inventoryAgent.checkStock(request.getItemName());
            if (stock < request.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for manual approval");
            }
            inventoryAgent.deductStock(request.getItemName(), request.getQuantity());
            request.setStatus("APPROVED");
            auditAgent.logAction("MANUAL_APPROVE", adminEmail, requestId);
            notificationAgent.notifyUser(request.getUserEmail(), requestId, "approved", null);
        } else {
            request.setStatus("REJECTED");
            request.setRejectionReason(reason != null ? reason : "Rejected by admin");
            auditAgent.logAction("MANUAL_REJECT", adminEmail, requestId + ": " + reason);
            notificationAgent.notifyUser(request.getUserEmail(), requestId, "rejected", reason);
        }

        request.setResolvedAt(LocalDateTime.now());
        return supplyRequestRepository.save(request);
    }
}
;
    }
}