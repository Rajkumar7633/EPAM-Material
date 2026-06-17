package com.epam.edp.demo.dto.booking;

public record CreateChangeRequestDTO(
        String date,
        String duration,
        String mealPlan,
        GuestsDTO guests
) {
}
