package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.config.AIModerationConfig;
import com.epam.edp.demo.dto.moderation.ModerationRequest;
import com.epam.edp.demo.dto.moderation.ModerationResult;
import com.epam.edp.demo.dto.moderation.ModerationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AIModerationServiceImplTest {

    private AIModerationServiceImpl moderationService;
    private AIModerationConfig config;

    @BeforeEach
    void setUp() {
        config = new AIModerationConfig();
        config.setEnabled(false); // Disable for unit tests
        moderationService = new AIModerationServiceImpl(config);
    }

    @Test
    void testModerateContent_WhenDisabled_ShouldApprove() {
        ModerationRequest request = new ModerationRequest("Great service!");
        
        ModerationResult result = moderationService.moderateContent(request);
        
        assertTrue(result.isApproved());
        assertEquals(ModerationStatus.APPROVED, result.getStatus());
        assertEquals("Moderation is disabled", result.getReason());
    }

    @Test
    void testModerateContent_WhenContentIsEmpty_ShouldApprove() {
        ModerationRequest request = new ModerationRequest("");
        
        ModerationResult result = moderationService.moderateContent(request);
        
        assertTrue(result.isApproved());
        assertEquals(ModerationStatus.APPROVED, result.getStatus());
        assertEquals("No content to moderate", result.getReason());
    }

    @Test
    void testModerateContent_WhenContentIsNull_ShouldApprove() {
        ModerationRequest request = new ModerationRequest(null);
        
        ModerationResult result = moderationService.moderateContent(request);
        
        assertTrue(result.isApproved());
        assertEquals(ModerationStatus.APPROVED, result.getStatus());
        assertEquals("No content to moderate", result.getReason());
    }
}
