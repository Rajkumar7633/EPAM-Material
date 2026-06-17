package com.officesupply.agents;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationAgent {

    private final Map<String, List<String>> userNotifications = new ConcurrentHashMap<>();
    private final AuditAgent auditAgent;

    public NotificationAgent(AuditAgent auditAgent) {
        this.auditAgent = auditAgent;
    }

    public void notifyUser(String userEmail, String requestId, String status, String reason) {
        String message = buildMessage(requestId, status, reason);
        userNotifications.computeIfAbsent(userEmail, k -> new ArrayList<>()).add(message);
        auditAgent.logAction("NOTIFICATION_SENT", "SYSTEM", userEmail + ": " + message);
        System.out.println("🔔 NOTIFICATION → " + userEmail + ": " + message);
    }

    public List<String> getNotifications(String userEmail) {
        return userNotifications.getOrDefault(userEmail, List.of());
    }

    private String buildMessage(String requestId, String status, String reason) {
        if ("approved".equalsIgnoreCase(status)) {
            return "✅ Request " + requestId + " has been APPROVED!";
        }
        return "❌ Request " + requestId + " was REJECTED. Reason: " + (reason != null ? reason : "N/A");
    }
}
