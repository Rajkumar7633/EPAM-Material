package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.booking.BookingDetailResponseDTO;
import com.epam.edp.demo.dto.booking.ConfirmBookingResponseDTO;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplConfirmTest {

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
                bookingRepository, tourRepository, userRepository, bookingMapper, eventPublisher, s3DocumentService);
    }

    private BookingEntity bookedWithDocs() {
        BookingEntity b = new BookingEntity();
        b.setId("b1");
        b.setUserId("user1");
        b.setTourId("t1");
        b.setTravelAgentId("agent1");
        b.setState("BOOKED");
        b.setDocumentCount(2);
        b.setDocumentUrls(List.of("passport.pdf", "payment.pdf"));
        return b;
    }

    @Test
    void confirmBooking_success_transitionsToConfirmed() {
        BookingEntity booking = bookedWithDocs();
        TourEntity tour = new TourEntity();
        tour.setId("t1");
        User agent = new User("a@x.com", "h", "A", "B", Role.TRAVEL_AGENT);
        User customer = new User("c@x.com", "h", "C", "D", Role.CUSTOMER);
        BookingDetailResponseDTO detail = new BookingDetailResponseDTO(
                "b1", "t1", "CONFIRMED", null, null, null, null, null, null, null, null, null, null, null, null, null);

        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(tour));
        when(userRepository.findById("agent1")).thenReturn(Optional.of(agent));
        when(userRepository.findById("user1")).thenReturn(Optional.of(customer));
        when(bookingMapper.toBookingDetailResponse(any(), any(), any(), any())).thenReturn(detail);

        ConfirmBookingResponseDTO result = service.confirmBooking("b1", "agent1");

        assertEquals("CONFIRMED", booking.getState());
        assertEquals("Booking confirmed successfully", result.message());
        verify(bookingRepository, atLeastOnce()).save(booking);
    }

    @Test
    void confirmBooking_noDocuments_throwsIllegalState() {
        BookingEntity booking = bookedWithDocs();
        booking.setDocumentCount(0);
        booking.setDocumentUrls(null);
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(IllegalStateException.class, () -> service.confirmBooking("b1", "agent1"));
    }

    @Test
    void confirmBooking_notAssignedAgent_throwsAccessDenied() {
        BookingEntity booking = bookedWithDocs();
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(AccessDeniedException.class, () -> service.confirmBooking("b1", "other-agent"));
    }

    @Test
    void confirmBooking_alreadyConfirmed_throwsIllegalState() {
        BookingEntity booking = bookedWithDocs();
        booking.setState("CONFIRMED");
        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        assertThrows(IllegalStateException.class, () -> service.confirmBooking("b1", "agent1"));
    }

    @Test
    void confirmBooking_notFound_throwsResourceNotFound() {
        when(bookingRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.confirmBooking("missing", "agent1"));
    }
}
