package com.epam.edp.demo.dto.booking;

public record PendingChangeRequestDTO(
        String status,
        String date,
        String duration,
        String mealPlan,
        String guests,
        String tourStartDateIso
) {
}
