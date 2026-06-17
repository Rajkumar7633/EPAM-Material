package com.epam.edp.demo.dto.booking;

public class CancelBookingResponseDTO {
    private String message;
    private boolean feeApplied;

    public CancelBookingResponseDTO() {}

    public CancelBookingResponseDTO(String message, boolean feeApplied) {
        this.message = message;
        this.feeApplied = feeApplied;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public boolean isFeeApplied() { return feeApplied; }
    public void setFeeApplied(boolean feeApplied) { this.feeApplied = feeApplied; }
}
