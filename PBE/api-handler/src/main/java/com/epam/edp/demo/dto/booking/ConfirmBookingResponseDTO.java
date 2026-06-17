package com.epam.edp.demo.dto.booking;

public record ConfirmBookingResponseDTO(
        String message,
        BookingDetailResponseDTO booking
) {
}
