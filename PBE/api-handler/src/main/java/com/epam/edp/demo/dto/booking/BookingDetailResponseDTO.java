package com.epam.edp.demo.dto.booking;

import java.util.List;

public record BookingDetailResponseDTO(
        String id,
        String tourId,
        String state,
        String tourImageUrl,
        String name,
        String destination,
        TourDetailsInBookingDTO tourDetails,
        TravelAgentDTO travelAgent,
        CustomerDetailsDTO customerDetails,
        List<String> documentUrls,
        String freeCancelation,
        String tourType,
        Double rating,
        String canceledBy,
        String cancelReason,
        PendingChangeRequestDTO pendingChangeRequest
) {
}
