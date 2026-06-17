package com.epam.edp.demo.dto.booking;

public class UpdateBookingResponseDTO {
    private String message;
    private BookingDetailResponseDTO booking;

    public UpdateBookingResponseDTO() {}

    public UpdateBookingResponseDTO(String message, BookingDetailResponseDTO booking) {
        this.message = message;
        this.booking = booking;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public BookingDetailResponseDTO getBooking() { return booking; }
    public void setBooking(BookingDetailResponseDTO booking) { this.booking = booking; }
}
