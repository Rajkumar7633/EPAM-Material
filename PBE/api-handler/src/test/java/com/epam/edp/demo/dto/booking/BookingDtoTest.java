package com.epam.edp.demo.dto.booking;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookingDtoTest {

    // ── BookingDetailResponseDTO (record) ─────────────────────────────────────

    @Test
    void bookingDetailResponseDTO_constructorAndAccessors() {
        TourDetailsInBookingDTO tourDetails = new TourDetailsInBookingDTO("Jun 1, 2025 (7 days)", "BB", "2 adults", "$2800", "0 items");
        TravelAgentDTO agent = new TravelAgentDTO("Agent Smith", "agent@example.com", null, null);

        BookingDetailResponseDTO dto = new BookingDetailResponseDTO(
                "b1", "t1", "BOOKED", "http://img.jpg", "Paris Tour", "Paris",
                tourDetails, agent, null, List.of(), null, null, null, "CUSTOMER", "reason", null);

        assertEquals("b1", dto.id());
        assertEquals("BOOKED", dto.state());
        assertEquals("http://img.jpg", dto.tourImageUrl());
        assertEquals("Paris Tour", dto.name());
        assertEquals("Paris", dto.destination());
        assertEquals(tourDetails, dto.tourDetails());
        assertEquals(agent, dto.travelAgent());
        assertEquals("CUSTOMER", dto.canceledBy());
        assertEquals("reason", dto.cancelReason());
    }

    // ── UpdateBookingRequestDTO (record with defensive copy) ──────────────────

    @Test
    void updateBookingRequestDTO_withNonNullList_defensive() {
        PersonalDetailDTO pd = new PersonalDetailDTO();
        pd.setFirstName("Jane");
        List<PersonalDetailDTO> original = new java.util.ArrayList<>(List.of(pd));

        UpdateBookingRequestDTO dto = new UpdateBookingRequestDTO(
                "2099-06-01", "7 days", "BB", null, original, "OFFLINE", true, "PHONE");
        original.clear();

        assertFalse(dto.personalDetails().isEmpty(), "Should be a defensive copy");
    }

    @Test
    void updateBookingRequestDTO_withNullList_nullPreserved() {
        UpdateBookingRequestDTO dto = new UpdateBookingRequestDTO(
                null, null, null, null, null, null, null, null);
        assertNull(dto.personalDetails());
    }

    // ── TourDetailsInBookingDTO ───────────────────────────────────────────────

    @Test
    void tourDetailsInBookingDTO_gettersAndSetters() {
        TourDetailsInBookingDTO dto = new TourDetailsInBookingDTO("date", "BB", "2 adults", "$100", "0 items");

        assertEquals("date", dto.getDate());
        assertEquals("BB", dto.getMealPlan());
        assertEquals("2 adults", dto.getGuests());
        assertEquals("$100", dto.getTotalPrice());
        assertEquals("0 items", dto.getDocuments());

        dto.setDate("new-date");
        dto.setMealPlan("HB");
        dto.setGuests("3 adults");
        dto.setTotalPrice("$200");
        dto.setDocuments("2 items");

        assertEquals("new-date", dto.getDate());
        assertEquals("HB", dto.getMealPlan());
        assertEquals("3 adults", dto.getGuests());
        assertEquals("$200", dto.getTotalPrice());
        assertEquals("2 items", dto.getDocuments());
    }

    // ── TravelAgentDTO ────────────────────────────────────────────────────────

    @Test
    void travelAgentDTO_gettersAndSetters() {
        TravelAgentDTO dto = new TravelAgentDTO("Agent Smith", "agent@example.com", "+1234", "http://messenger");

        assertEquals("Agent Smith", dto.getName());
        assertEquals("agent@example.com", dto.getEmail());
        assertEquals("+1234", dto.getPhone());
        assertEquals("http://messenger", dto.getMessenger());

        dto.setName("New Name");
        dto.setEmail("new@example.com");
        dto.setPhone("+9999");
        dto.setMessenger("http://new");

        assertEquals("New Name", dto.getName());
        assertEquals("new@example.com", dto.getEmail());
    }

    // ── DocumentUploadResponseDTO ─────────────────────────────────────────────

    @Test
    void documentUploadResponseDTO_allConstructors() {
        DocumentUploadResponseDTO dto1 = new DocumentUploadResponseDTO();
        assertNull(dto1.getMessage());

        DocumentUploadResponseDTO dto2 = new DocumentUploadResponseDTO("uploaded", 2, List.of("url1", "url2"));
        assertEquals("uploaded", dto2.getMessage());
        assertEquals(2, dto2.getTotalDocuments());
        assertEquals(2, dto2.getDocumentUrls().size());

        dto2.setMessage("new msg");
        dto2.setTotalDocuments(5);
        dto2.setDocumentUrls(List.of("x"));
        assertEquals("new msg", dto2.getMessage());
        assertEquals(5, dto2.getTotalDocuments());
        assertEquals(1, dto2.getDocumentUrls().size());
    }

    // ── CancelBookingResponseDTO ──────────────────────────────────────────────

    @Test
    void cancelBookingResponseDTO_allConstructors() {
        CancelBookingResponseDTO dto1 = new CancelBookingResponseDTO();
        assertFalse(dto1.isFeeApplied());

        CancelBookingResponseDTO dto2 = new CancelBookingResponseDTO("canceled", true);
        assertEquals("canceled", dto2.getMessage());
        assertTrue(dto2.isFeeApplied());

        dto2.setMessage("new");
        dto2.setFeeApplied(false);
        assertEquals("new", dto2.getMessage());
        assertFalse(dto2.isFeeApplied());
    }

    // ── GuestsDTO ─────────────────────────────────────────────────────────────

    @Test
    void guestsDTO_gettersAndSetters() {
        GuestsDTO dto = new GuestsDTO();
        dto.setAdult(3);
        dto.setChildren(1);
        assertEquals(3, dto.getAdult());
        assertEquals(1, dto.getChildren());
    }

    // ── PersonalDetailDTO ─────────────────────────────────────────────────────

    @Test
    void personalDetailDTO_gettersAndSetters() {
        PersonalDetailDTO dto = new PersonalDetailDTO();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        assertEquals("John", dto.getFirstName());
        assertEquals("Doe", dto.getLastName());
    }

    // ── CancelBookingRequestDTO ───────────────────────────────────────────────

    @Test
    void cancelBookingRequestDTO_getterAndSetter() {
        CancelBookingRequestDTO dto = new CancelBookingRequestDTO();
        dto.setReason("Changed plans");
        assertEquals("Changed plans", dto.getReason());
    }
}
