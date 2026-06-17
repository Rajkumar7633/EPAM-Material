package com.epam.edp.demo.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import com.epam.edp.demo.service.S3DocumentService;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.booking.BookingDetailResponseDTO;
import com.epam.edp.demo.dto.booking.ChangeRequestResponseDTO;
import com.epam.edp.demo.dto.booking.CreateChangeRequestDTO;
import com.epam.edp.demo.dto.booking.GuestsDTO;
import com.epam.edp.demo.dto.booking.UpdateBookingRequestDTO;
import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.mapper.BookingMapper;
import com.epam.edp.demo.repository.BookingRepository;
import com.epam.edp.demo.repository.TourRepository;
import com.epam.edp.demo.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplChangeRequestTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private TourRepository tourRepository;
    @Mock private UserRepository userRepository;
    @Mock private BookingMapper bookingMapper;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private S3DocumentService s3DocumentService;

    private BookingServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BookingServiceImpl(
                bookingRepository,
                tourRepository,
                userRepository,
                bookingMapper,
                eventPublisher,
                s3DocumentService);
    }

    @Test
    void updateBooking_withoutOfflineConfirmation_throws() {
        BookingEntity booking = buildBooking("BOOKED");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        UpdateBookingRequestDTO request = new UpdateBookingRequestDTO(
                "2099-07-01", "7 days", "HB", null, null, null, null, null);

        assertThrows(IllegalArgumentException.class,
                () -> service.updateBooking("b1", "agent1", request));
    }

    @Test
    void updateBooking_withOfflineConfirmation_appliesChanges() {
        BookingEntity booking = buildBooking("BOOKED");
        TourEntity tour = buildTour();
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(tour));
        when(userRepository.findById("agent1")).thenReturn(Optional.of(buildAgent()));
        when(bookingMapper.toBookingDetailResponse(any(), any(), any(), any()))
                .thenReturn(detailDto());

        UpdateBookingRequestDTO request = offlineUpdate("2099-07-01", "7 days", "HB", null);
        service.updateBooking("b1", "agent1", request);

        assertEquals("2099-07-01", booking.getDate());
        assertEquals("HB", booking.getMealPlan());
        verify(bookingRepository).save(booking);
    }

    @Test
    void createChangeRequest_storesPendingForCustomer() {
        BookingEntity booking = buildBooking("BOOKED");
        TourEntity tour = buildTour();
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(tour));
        when(bookingMapper.toBookingDetailResponse(any(), any(), any(), any()))
                .thenReturn(detailDto());

        GuestsDTO guests = new GuestsDTO();
        guests.setAdult(2);
        guests.setChildren(1);
        CreateChangeRequestDTO request = new CreateChangeRequestDTO(
                "2099-08-01", "7 days", "FB", guests);

        ChangeRequestResponseDTO result = service.createChangeRequest("b1", "agent1", request);

        assertEquals("PENDING", booking.getPendingChangeStatus());
        assertEquals("2099-08-01", booking.getPendingChangeDate());
        assertEquals(2, booking.getPendingChangeAdultCount());
        assertEquals("Change request sent to customer for approval", result.getMessage());
        verify(bookingRepository).save(booking);
    }

    @Test
    void approveChangeRequest_appliesPendingAndClears() {
        BookingEntity booking = buildBooking("BOOKED");
        booking.setPendingChangeStatus("PENDING");
        booking.setPendingChangeDate("2099-09-01");
        booking.setPendingChangeDuration("7 days");
        booking.setPendingChangeMealPlan("AI");
        booking.setPendingChangeAdultCount(3);
        booking.setPendingChangeChildrenCount(0);

        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(bookingMapper.toBookingDetailResponse(any(), any(), any(), any()))
                .thenReturn(detailDto());

        service.approveChangeRequest("b1", "user1");

        assertEquals("2099-09-01", booking.getDate());
        assertEquals("AI", booking.getMealPlan());
        assertEquals(3, booking.getAdultCount());
        assertNull(booking.getPendingChangeStatus());
    }

    @Test
    void rejectChangeRequest_clearsPendingWithoutApplying() {
        BookingEntity booking = buildBooking("BOOKED");
        booking.setPendingChangeStatus("PENDING");
        booking.setPendingChangeDate("2099-09-01");
        booking.setPendingChangeMealPlan("AI");

        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(bookingMapper.toBookingDetailResponse(any(), any(), any(), any()))
                .thenReturn(detailDto());

        service.rejectChangeRequest("b1", "user1");

        assertNull(booking.getPendingChangeStatus());
        assertEquals("2025-01-17", booking.getDate());
    }

    @Test
    void approveChangeRequest_byAgent_throwsAccessDenied() {
        BookingEntity booking = buildBooking("BOOKED");
        booking.setPendingChangeStatus("PENDING");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(AccessDeniedException.class,
                () -> service.approveChangeRequest("b1", "agent1"));
    }

    private static UpdateBookingRequestDTO offlineUpdate(
            String date, String duration, String meal, GuestsDTO guests) {
        return new UpdateBookingRequestDTO(
                date, duration, meal, guests, null, "OFFLINE", true, "PHONE");
    }

    private static BookingEntity buildBooking(String state) {
        BookingEntity booking = new BookingEntity();
        booking.setId("b1");
        booking.setUserId("user1");
        booking.setTourId("t1");
        booking.setTravelAgentId("agent1");
        booking.setState(state);
        booking.setDate("2025-01-17");
        booking.setDuration("7 days");
        booking.setMealPlan("BB");
        booking.setAdultCount(1);
        booking.setChildrenCount(0);
        booking.setPersonalDetails(List.of(Map.of("firstName", "John", "lastName", "Doe")));
        return booking;
    }

    private static TourEntity buildTour() {
        TourEntity tour = new TourEntity();
        tour.setId("t1");
        tour.setDurations(List.of("7 days", "10 days"));
        tour.setMealPlans(List.of("Breakfast (BB)", "Half-board (HB)", "Full-board (FB)", "All inclusive (AI)"));
        tour.setAdultsMaxValue(5);
        tour.setChildrenMaxValue(3);
        tour.setTotalMaxValue(6);
        return tour;
    }

    private static User buildAgent() {
        return new User("agent@travel.com", "hash", "Agent", "Smith", Role.TRAVEL_AGENT);
    }

    private static BookingDetailResponseDTO detailDto() {
        return new BookingDetailResponseDTO(
                "b1", "t1", "BOOKED", null, null, null, null, null, null, null, null, null, null, null, null, null);
    }
}
