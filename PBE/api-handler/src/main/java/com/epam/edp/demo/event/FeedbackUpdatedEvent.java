package com.epam.edp.demo.event;

public record FeedbackUpdatedEvent(String bookingId, String tourId, String reviewId, String action) {
}
