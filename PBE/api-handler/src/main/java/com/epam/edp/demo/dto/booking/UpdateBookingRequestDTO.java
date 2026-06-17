package com.epam.edp.demo.dto.booking;

import java.util.List;

public record UpdateBookingRequestDTO(
        String date,
        String duration,
        String mealPlan,
        GuestsDTO guests,
        List<PersonalDetailDTO> personalDetails,
        String confirmationMode,
        Boolean customerConfirmedOffline,
        String offlineChannel
) {

    /**
     * Compact constructor that provides a defensive copy of the mutable list.
     */
    public UpdateBookingRequestDTO {
        personalDetails = personalDetails != null
                ? List.copyOf(personalDetails)
                : null;
    }
}