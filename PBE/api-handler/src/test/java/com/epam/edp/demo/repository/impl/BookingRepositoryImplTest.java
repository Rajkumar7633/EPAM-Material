package com.epam.edp.demo.repository.impl;

import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DataMongoTest
@ActiveProfiles("test")
class BookingRepositoryImplTest {

    @Autowired
    private BookingRepository bookingRepository;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();

        BookingEntity booking = new BookingEntity();
        booking.setId("123e4567-e89b-12d3-a456-426614174020");
        booking.setUserId("123e4567-e89b-12d3-a456-426614174010");
        booking.setTourId("123e4567-e89b-12d3-a456-426614174003");
        booking.setTravelAgentId("123e4567-e89b-12d3-a456-426614174011");
        booking.setState("BOOKED");
        booking.setDate("2025-01-17");
        booking.setDuration("7 days");
        booking.setMealPlan("BB");
        booking.setAdultCount(1);
        booking.setChildrenCount(0);
        booking.setPersonalDetails(List.of(Map.of("firstName", "Jhonson", "lastName", "Doe")));
        booking.setDocumentCount(0);
        bookingRepository.save(booking);
    }

    @Test
    void findByUserId_existingUser_returnsSeedBooking() {
        List<BookingEntity> bookings = bookingRepository
                .findByUserId("123e4567-e89b-12d3-a456-426614174010");
        assertEquals(1, bookings.size());
        assertEquals("BOOKED", bookings.get(0).getState());
    }

    @Test
    void findByUserId_unknownUser_returnsEmpty() {
        List<BookingEntity> bookings = bookingRepository.findByUserId("non-existing-user");
        assertTrue(bookings.isEmpty());
    }

    @Test
    void save_newBooking_canBeRetrieved() {
        BookingEntity booking = new BookingEntity();
        booking.setId("new-booking-id");
        booking.setUserId("new-user-id");
        booking.setState("BOOKED");

        bookingRepository.save(booking);

        List<BookingEntity> result = bookingRepository.findByUserId("new-user-id");
        assertEquals(1, result.size());
        assertEquals("new-booking-id", result.get(0).getId());
    }

    @Test
    void save_existingBooking_overwritesIt() {
        BookingEntity booking = new BookingEntity();
        booking.setId("123e4567-e89b-12d3-a456-426614174020");
        booking.setUserId("123e4567-e89b-12d3-a456-426614174010");
        booking.setState("CANCELED");

        bookingRepository.save(booking);

        List<BookingEntity> result = bookingRepository
                .findByUserId("123e4567-e89b-12d3-a456-426614174010");
        assertEquals(1, result.size());
        assertEquals("CANCELED", result.get(0).getState());
    }

    @Test
    void findById_existingId_returnsBooking() {
        var result = bookingRepository.findById("123e4567-e89b-12d3-a456-426614174020");
        assertTrue(result.isPresent());
        assertEquals("BOOKED", result.get().getState());
    }

    @Test
    void findById_unknownId_returnsEmpty() {
        var result = bookingRepository.findById("non-existing-id");
        assertTrue(result.isEmpty());
    }

    @Test
    void findAll_returnsAllBookings() {
        List<BookingEntity> all = bookingRepository.findAll();
        assertEquals(1, all.size());
    }

    @Test
    void findByState_matchingState_returnsBookings() {
        List<BookingEntity> result = bookingRepository.findByState("BOOKED");
        assertEquals(1, result.size());
        assertEquals("BOOKED", result.get(0).getState());
    }

    @Test
    void findByState_noMatch_returnsEmpty() {
        List<BookingEntity> result = bookingRepository.findByState("FINISHED");
        assertTrue(result.isEmpty());
    }

    @Test
    void findByTourIdAndState_match_returnsBooking() {
        List<BookingEntity> result = bookingRepository.findByTourIdAndState(
                "123e4567-e89b-12d3-a456-426614174003", "BOOKED");
        assertEquals(1, result.size());
    }

    @Test
    void findByTourIdAndState_wrongState_returnsEmpty() {
        List<BookingEntity> result = bookingRepository.findByTourIdAndState(
                "123e4567-e89b-12d3-a456-426614174003", "CANCELED");
        assertTrue(result.isEmpty());
    }

    @Test
    void findByTravelAgentId_existingAgent_returnsBookings() {
        List<BookingEntity> result = bookingRepository
                .findByTravelAgentId("123e4567-e89b-12d3-a456-426614174011");
        assertEquals(1, result.size());
    }

    @Test
    void findByTravelAgentId_unknownAgent_returnsEmpty() {
        List<BookingEntity> result = bookingRepository.findByTravelAgentId("unknown-agent");
        assertTrue(result.isEmpty());
    }
}
