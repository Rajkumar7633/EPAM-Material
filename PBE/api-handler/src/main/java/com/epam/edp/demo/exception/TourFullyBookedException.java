package com.epam.edp.demo.exception;

/**
 * Thrown when a booking request cannot be fulfilled because the tour has
 * reached its maximum guest capacity across all active bookings.
 * Maps to HTTP 409 Conflict.
 */
public class TourFullyBookedException extends RuntimeException {

    public TourFullyBookedException(String message) {
        super(message);
    }
}

