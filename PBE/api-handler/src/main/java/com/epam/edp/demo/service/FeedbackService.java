package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.feedback.FeedbackRequestDTO;
import com.epam.edp.demo.dto.feedback.FeedbackResponseDTO;

public interface FeedbackService {
    FeedbackResponseDTO submitFeedback(String bookingId, String currentUserId, FeedbackRequestDTO request);
    FeedbackResponseDTO updateFeedback(String bookingId, String currentUserId, FeedbackRequestDTO request);
    FeedbackResponseDTO getFeedback(String bookingId, String currentUserId);
}
