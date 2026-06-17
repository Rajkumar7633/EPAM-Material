package com.epam.edp.demo.domain;

import java.util.Arrays;

public enum CancellationReason {
    CUSTOMER_EMERGENCY("Customer's Emergency"),
    HOTEL_EMERGENCY("Hotel Emergency"),
    SAFETY_CONCERNS("Safety concerns"),
    INSUFFICIENT_BOOKINGS("Insufficient bookings");

    private final String displayLabel;

    CancellationReason(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }

    public static String resolveDisplayLabel(String reason) {
        if (reason == null || reason.isBlank()) {
            return null;
        }
        return Arrays.stream(values())
                .filter(r -> r.name().equalsIgnoreCase(reason)
                        || r.displayLabel.equalsIgnoreCase(reason))
                .findFirst()
                .map(CancellationReason::getDisplayLabel)
                .orElse(reason);
    }
}
