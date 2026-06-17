package com.epam.edp.demo.dto.booking;

public class CreateBookingResponseDetailsDTO {
    private String freeCancelation;
    private String details;

    public CreateBookingResponseDetailsDTO(String freeCancelation, String details) {
        this.freeCancelation = freeCancelation;
        this.details = details;
    }

    public String getFreeCancelation() { return freeCancelation; }
    public void setFreeCancelation(String freeCancelation) { this.freeCancelation = freeCancelation; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
