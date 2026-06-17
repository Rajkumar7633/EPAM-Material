package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.moderation.ModerationRequest;
import com.epam.edp.demo.dto.moderation.ModerationResult;

public interface AIModerationService {
    /**
     * Moderates the given content using AI.
     * 
     * @param request The moderation request containing content to moderate
     * @return ModerationResult containing approval status and reason
     */
    ModerationResult moderateContent(ModerationRequest request);
}
