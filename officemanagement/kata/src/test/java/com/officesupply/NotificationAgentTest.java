package com.officesupply;

import com.officesupply.agents.AuditAgent;
import com.officesupply.agents.NotificationAgent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("NotificationAgent Tests")
public class NotificationAgentTest {

    @Mock private AuditAgent auditAgent;
    private NotificationAgent notificationAgent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        notificationAgent = new NotificationAgent(auditAgent);
        doNothing().when(auditAgent).logAction(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Notify: sends approved notification")
    void testNotifyUser_Approved() {
        notificationAgent.notifyUser("raj@gmail.com", "REQ-001", "approved", "Stock available");

        List<String> notifications = notificationAgent.getNotifications("raj@gmail.com");
        assertEquals(1, notifications.size());
        assertTrue(notifications.get(0).contains("APPROVED"));
        verify(auditAgent).logAction(eq("NOTIFICATION_SENT"), eq("SYSTEM"), contains("raj@gmail.com"));
    }

    @Test
    @DisplayName("Notify: sends rejected notification")
    void testNotifyUser_Rejected() {
        notificationAgent.notifyUser("raj@gmail.com", "REQ-002", "rejected", "Insufficient stock");

        List<String> notifications = notificationAgent.getNotifications("raj@gmail.com");
        assertEquals(1, notifications.size());
        assertTrue(notifications.get(0).contains("REJECTED"));
    }

    @Test
    @DisplayName("Notify: multiple notifications for same user")
    void testNotifyUser_MultipleNotifications() {
        notificationAgent.notifyUser("raj@gmail.com", "REQ-001", "approved", "OK");
        notificationAgent.notifyUser("raj@gmail.com", "REQ-002", "rejected", "No stock");

        List<String> notifications = notificationAgent.getNotifications("raj@gmail.com");
        assertEquals(2, notifications.size());
    }

    @Test
    @DisplayName("Notify: returns empty for user with no notifications")
    void testGetNotifications_EmptyForUnknownUser() {
        List<String> notifications = notificationAgent.getNotifications("nobody@gmail.com");
        assertTrue(notifications.isEmpty());
    }

    @Test
    @DisplayName("Notify: rejected notification with null reason shows N/A")
    void testNotifyUser_RejectedWithNullReason() {
        notificationAgent.notifyUser("raj@gmail.com", "REQ-003", "rejected", null);

        List<String> notifications = notificationAgent.getNotifications("raj@gmail.com");
        assertEquals(1, notifications.size());
        assertTrue(notifications.get(0).contains("N/A"));
    }
}
