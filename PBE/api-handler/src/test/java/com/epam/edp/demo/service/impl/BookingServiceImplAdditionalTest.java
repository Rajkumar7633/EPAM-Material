package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.booking.*;
import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.mapper.BookingMapper;
import com.epam.edp.demo.repository.BookingRepository;
import com.epam.edp.demo.repository.TourRepository;
import com.epam.edp.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import com.epam.edp.demo.service.S3DocumentService;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplAdditionalTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private TourRepository tourRepository;
    @Mock private UserRepository userRepository;
    @Mock private BookingMapper bookingMapper;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private S3DocumentService s3DocumentService;

    private BookingServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BookingServiceImpl(bookingRepository, tourRepository, userRepository, bookingMapper, eventPublisher, s3DocumentService);
    }

    private BookingEntity buildBooking(String id, String userId, String agentId, String state) {
        BookingEntity b = new BookingEntity();
        b.setId(id);
        b.setUserId(userId);
        b.setTourId("t1");
        b.setTravelAgentId(agentId);
        b.setState(state);
        b.setDate("2099-12-31");
        b.setDuration("7 days");
        b.setMealPlan("BB");
        b.setAdultCount(2);
        b.setChildrenCount(0);
        return b;
    }

    private TourEntity buildTour() {
        TourEntity t = new TourEntity();
        t.setId("t1");
        t.setName("Paris Adventure");
        t.setDurations(List.of("7 days"));
        t.setMealPlans(List.of("Breakfast (BB)", "Half-board (HB)"));
        t.setAdultsMaxValue(4);
        t.setChildrenMaxValue(2);
        t.setTotalMaxValue(6);
        t.setPrice(Map.of("7 days", "$1400"));
        t.setImageUrls(List.of());
        return t;
    }

    private User buildAgent() {
        return new User("agent@travel.com", "hash", "Agent", "Smith", Role.TRAVEL_AGENT);
    }

    // ── getBookingById ────────────────────────────────────────────────────────

    @Test
    void getBookingById_ownerAccess_returnsDetail() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        User agent = buildAgent();
        BookingDetailResponseDTO detail = new BookingDetailResponseDTO("b1", "t1", "BOOKED", null, null, null, null, null, null, null, null, null, null, null, null, null);

        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(userRepository.findById("agent1")).thenReturn(Optional.of(agent));
        when(bookingMapper.toBookingDetailResponse(any(), any(), any(), any())).thenReturn(detail);

        BookingDetailResponseDTO result = service.getBookingById("b1", "user1");

        assertNotNull(result);
        verify(bookingMapper).toBookingDetailResponse(any(), any(), any(), any());
    }

    @Test
    void getBookingById_agentAccess_returnsDetail() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        BookingDetailResponseDTO detail = new BookingDetailResponseDTO("b1", "t1", "BOOKED", null, null, null, null, null, null, null, null, null, null, null, null, null);

        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(userRepository.findById("agent1")).thenReturn(Optional.of(buildAgent()));
        when(bookingMapper.toBookingDetailResponse(any(), any(), any(), any())).thenReturn(detail);

        BookingDetailResponseDTO result = service.getBookingById("b1", "agent1");

        assertNotNull(result);
    }

    @Test
    void getBookingById_notFound_throwsResourceNotFoundException() {
        when(bookingRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getBookingById("missing", "user1"));
    }

    @Test
    void getBookingById_accessDenied_throwsAccessDeniedException() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(AccessDeniedException.class, () -> service.getBookingById("b1", "stranger"));
    }

    @Test
    void getBookingById_noAssignedAgent_returnsDetail() {
        BookingEntity booking = buildBooking("b1", "user1", null, "BOOKED");
        BookingDetailResponseDTO detail = new BookingDetailResponseDTO("b1", "t1", "BOOKED", null, null, null, null, null, null, null, null, null, null, null, null, null);

        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(bookingMapper.toBookingDetailResponse(any(), any(), isNull(), isNull())).thenReturn(detail);

        BookingDetailResponseDTO result = service.getBookingById("b1", "user1");

        assertNotNull(result);
    }

    // ── cancelBooking ─────────────────────────────────────────────────────────

    @Test
    void cancelBooking_farFromStart_noFee() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        booking.setDate("2099-12-31");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        CancelBookingResponseDTO result = service.cancelBooking("b1", "user1", null);

        assertFalse(result.isFeeApplied());
        assertTrue(result.getMessage().contains("No cancellation fee"));
        verify(bookingRepository).save(booking);
        assertEquals("CANCELED", booking.getState());
        assertEquals("CUSTOMER", booking.getCanceledBy());
    }

    @Test
    void cancelBooking_closeToStart_feeApplied() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        booking.setDate(LocalDate.now().plusDays(3).toString());
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        CancelBookingResponseDTO result = service.cancelBooking("b1", "user1", null);

        assertTrue(result.isFeeApplied());
        assertTrue(result.getMessage().contains("cancellation fee applies"));
    }

    @Test
    void cancelBooking_byAgent_setsAgentCanceledBy() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        service.cancelBooking("b1", "agent1", new CancelBookingRequestDTO("CUSTOMER_EMERGENCY"));

        assertEquals("TRAVEL AGENT", booking.getCanceledBy());
    }

    @Test
    void cancelBooking_withReason_setsReason() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        CancelBookingRequestDTO request = new CancelBookingRequestDTO();
        request.setReason("Changed plans");

        service.cancelBooking("b1", "user1", request);

        assertEquals("Changed plans", booking.getCancelReason());
    }

    @Test
    void cancelBooking_alreadyCanceled_throwsIllegalStateException() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "CANCELED");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(IllegalStateException.class, () -> service.cancelBooking("b1", "user1", null));
    }

    @Test
    void cancelBooking_started_throwsIllegalStateException() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "STARTED");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(IllegalStateException.class, () -> service.cancelBooking("b1", "user1", null));
    }

    @Test
    void cancelBooking_finished_throwsIllegalStateException() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "FINISHED");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(IllegalStateException.class, () -> service.cancelBooking("b1", "user1", null));
    }

    @Test
    void cancelBooking_invalidDate_noFee() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        booking.setDate("not-a-date");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        CancelBookingResponseDTO result = service.cancelBooking("b1", "user1", null);

        assertFalse(result.isFeeApplied());
    }

    @Test
    void cancelBooking_confirmedState_succeeds() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "CONFIRMED");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        CancelBookingResponseDTO result = service.cancelBooking("b1", "user1", null);

        assertEquals("CANCELED", booking.getState());
        assertNotNull(result);
    }

    // ── updateBooking ─────────────────────────────────────────────────────────

    @Test
    void updateBooking_bookedState_success() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        TourEntity tour = buildTour();
        User agent = buildAgent();
        UpdateBookingRequestDTO request = new UpdateBookingRequestDTO(
                "2099-07-01", "7 days", "HB", null, null, "OFFLINE", true, "PHONE");
        BookingDetailResponseDTO detail = new BookingDetailResponseDTO("b1", "t1", "BOOKED", null, null, null, null, null, null, null, null, null, null, null, null, null);

        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(tour));
        when(userRepository.findById("agent1")).thenReturn(Optional.of(agent));
        when(bookingMapper.toBookingDetailResponse(any(), any(), any(), any())).thenReturn(detail);

        UpdateBookingResponseDTO result = service.updateBooking("b1", "agent1", request);

        assertNotNull(result);
        assertEquals(
                "Booking updated successfully after offline customer confirmation",
                result.getMessage());
        verify(bookingRepository).save(booking);
        assertEquals("2099-07-01", booking.getDate());
        assertEquals("HB", booking.getMealPlan());
    }

    @Test
    void updateBooking_confirmedState_throwsIllegalStateException() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "CONFIRMED");
        UpdateBookingRequestDTO request = new UpdateBookingRequestDTO(
                null, null, null, null, null, "OFFLINE", true, "PHONE");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(IllegalStateException.class, () -> service.updateBooking("b1", "agent1", request));
    }

    @Test
    void updateBooking_startedState_throwsIllegalStateException() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "STARTED");
        UpdateBookingRequestDTO request = new UpdateBookingRequestDTO(
                null, null, null, null, null, "OFFLINE", true, "PHONE");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(IllegalStateException.class, () -> service.updateBooking("b1", "agent1", request));
    }

    @Test
    void updateBooking_canceledState_throwsIllegalStateException() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "CANCELED");
        UpdateBookingRequestDTO request = new UpdateBookingRequestDTO(
                null, null, null, null, null, "OFFLINE", true, "PHONE");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(IllegalStateException.class, () -> service.updateBooking("b1", "agent1", request));
    }

    @Test
    void updateBooking_withGuests_updatesGuestCount() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        GuestsDTO guests = new GuestsDTO();
        guests.setAdult(3);
        guests.setChildren(1);
        UpdateBookingRequestDTO request = new UpdateBookingRequestDTO(
                null, null, null, guests, null, "OFFLINE", true, "IN_PERSON");
        BookingDetailResponseDTO detail = new BookingDetailResponseDTO("b1", "t1", "BOOKED", null, null, null, null, null, null, null, null, null, null, null, null, null);

        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(userRepository.findById("agent1")).thenReturn(Optional.of(buildAgent()));
        when(bookingMapper.toBookingDetailResponse(any(), any(), any(), any())).thenReturn(detail);

        service.updateBooking("b1", "agent1", request);

        assertEquals(3, booking.getAdultCount());
        assertEquals(1, booking.getChildrenCount());
    }

    @Test
    void updateBooking_withPersonalDetails_updatesDetails() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        PersonalDetailDTO pd = new PersonalDetailDTO();
        pd.setFirstName("Jane");
        pd.setLastName("Doe");
        UpdateBookingRequestDTO request = new UpdateBookingRequestDTO(
                null, null, null, null, List.of(pd), "OFFLINE", true, "PHONE");
        BookingDetailResponseDTO detail = new BookingDetailResponseDTO("b1", "t1", "BOOKED", null, null, null, null, null, null, null, null, null, null, null, null, null);

        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(userRepository.findById("agent1")).thenReturn(Optional.of(buildAgent()));
        when(bookingMapper.toBookingDetailResponse(any(), any(), any(), any())).thenReturn(detail);

        service.updateBooking("b1", "agent1", request);

        assertNotNull(booking.getPersonalDetails());
        assertEquals("Jane", booking.getPersonalDetails().get(0).get("firstName"));
    }

    // ── uploadDocuments ───────────────────────────────────────────────────────

    @Test
    void uploadDocuments_bookedState_success() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        booking.setDocumentUrls(null);
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        DocumentUploadResponseDTO result = service.uploadDocuments("b1", "user1", List.of("url1", "url2"));

        assertEquals(2, result.getTotalDocuments());
        assertEquals(List.of("url1", "url2"), result.getDocumentUrls());
        verify(bookingRepository).save(booking);
    }

    @Test
    void uploadDocuments_appendsToExisting() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "BOOKED");
        booking.setDocumentUrls(List.of("existing-url"));
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        DocumentUploadResponseDTO result = service.uploadDocuments("b1", "user1", List.of("new-url"));

        assertEquals(2, result.getTotalDocuments());
        assertTrue(result.getDocumentUrls().contains("existing-url"));
        assertTrue(result.getDocumentUrls().contains("new-url"));
    }

    @Test
    void uploadDocuments_notBookedState_throwsIllegalStateException() {
        BookingEntity booking = buildBooking("b1", "user1", "agent1", "CONFIRMED");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(IllegalStateException.class, () ->
                service.uploadDocuments("b1", "user1", List.of("url")));
    }

    @Test
    void uploadDocuments_notFound_throwsResourceNotFoundException() {
        when(bookingRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                service.uploadDocuments("missing", "user1", List.of("url")));
    }

    // ── getBookingsByAgent ────────────────────────────────────────────────────

    @Test
    void getBookingsByAgent_success_returnsBookings() {
        User agent = buildAgent();
        BookingEntity booking = buildBooking("b1", "user1", agent.getId(), "BOOKED");
        BookedTourDTO dto = new BookedTourDTO();
        dto.setId("b1");
        dto.setName("Paris Adventure");

        when(userRepository.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(bookingRepository.findByTravelAgentId(agent.getId())).thenReturn(List.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(bookingMapper.toBookedTourDto(any(), any(), any(), any())).thenReturn(dto);

        BookedTourListResponseDTO result = service.getBookingsByAgent(agent.getId());

        assertEquals(1, result.getBookings().size());
    }

    @Test
    void getBookingsByAgent_agentNotFound_throwsResourceNotFoundException() {
        when(userRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getBookingsByAgent("unknown"));
    }

    @Test
    void getBookingsByAgent_noBookings_returnsEmpty() {
        User agent = buildAgent();
        when(userRepository.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(bookingRepository.findByTravelAgentId(agent.getId())).thenReturn(Collections.emptyList());

        BookedTourListResponseDTO result = service.getBookingsByAgent(agent.getId());

        assertTrue(result.getBookings().isEmpty());
    }

    @Test
    void getBookingsByAgent_dtoWithNullName_filtered() {
        User agent = buildAgent();
        BookingEntity booking = buildBooking("b1", "user1", agent.getId(), "BOOKED");
        BookedTourDTO dto = new BookedTourDTO();
        // name is null — should be filtered

        when(userRepository.findById(agent.getId())).thenReturn(Optional.of(agent));
        when(bookingRepository.findByTravelAgentId(agent.getId())).thenReturn(List.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(bookingMapper.toBookedTourDto(any(), any(), any(), any())).thenReturn(dto);

        BookedTourListResponseDTO result = service.getBookingsByAgent(agent.getId());

        assertTrue(result.getBookings().isEmpty());
    }
}
