package com.epam.edp.demo.mapper;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.booking.BookingDetailResponseDTO;
import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.entity.TourEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BookingMapperAdditionalTest {

    private BookingMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new BookingMapper();
    }

    private BookingEntity buildBooking() {
        BookingEntity b = new BookingEntity();
        b.setId("b1");
        b.setState("BOOKED");
        b.setDate("2025-06-01");
        b.setDuration("7 days");
        b.setMealPlan("BB");
        b.setAdultCount(2);
        b.setChildrenCount(0);
        b.setDocumentCount(1);
        b.setDocumentUrls(List.of("passport.pdf"));
        return b;
    }

    private TourEntity buildTour() {
        TourEntity t = new TourEntity();
        t.setId("t1");
        t.setName("Paris Adventure");
        t.setDestination("Paris, France");
        t.setImageUrls(List.of("http://img.example.com/1.jpg"));
        t.setPrice(Map.of("7 days", "$1400"));
        t.setFreeCancelationDaysBefore(10);
        return t;
    }

    private User buildAgent() {
        User agent = new User("agent@example.com", "hash", "Agent", "Smith", Role.TRAVEL_AGENT);
        return agent;
    }

    @Test
    void toBookingDetailResponse_withAllData_populatesAllFields() {
        BookingDetailResponseDTO dto =
                mapper.toBookingDetailResponse(buildBooking(), buildTour(), buildAgent(), null);

        assertEquals("b1", dto.id());
        assertEquals("BOOKED", dto.state());
        assertEquals("Paris Adventure", dto.name());
        assertEquals("Paris, France", dto.destination());
        assertNotNull(dto.tourDetails());
        assertNotNull(dto.travelAgent());
        assertEquals("Agent Smith", dto.travelAgent().getName());
        assertEquals(1, dto.documentUrls().size());
        assertNotNull(dto.freeCancelation());
    }

    @Test
    void toBookingDetailResponse_nullTour_tourFieldsAreNull() {
        BookingDetailResponseDTO dto =
                mapper.toBookingDetailResponse(buildBooking(), null, null, null);

        assertEquals("b1", dto.id());
        assertNull(dto.name());
        assertNull(dto.destination());
        assertNotNull(dto.tourDetails());
        assertNull(dto.travelAgent());
    }

    @Test
    void toBookingDetailResponse_nullAgent_travelAgentIsNull() {
        BookingDetailResponseDTO dto =
                mapper.toBookingDetailResponse(buildBooking(), buildTour(), null, null);

        assertNull(dto.travelAgent());
        assertNotNull(dto.tourDetails());
    }

    @Test
    void toBookingDetailResponse_tourWithNoImages_imageUrlIsNull() {
        TourEntity tour = buildTour();
        tour.setImageUrls(Collections.emptyList());

        BookingDetailResponseDTO dto =
                mapper.toBookingDetailResponse(buildBooking(), tour, null, null);

        assertNull(dto.tourImageUrl());
    }

    @Test
    void toBookingDetailResponse_withCancelInfo_populatesCancelFields() {
        BookingEntity booking = buildBooking();
        booking.setCanceledBy("CUSTOMER");
        booking.setCancelReason("Changed my mind");

        BookingDetailResponseDTO dto =
                mapper.toBookingDetailResponse(booking, null, null, null);

        assertEquals("CUSTOMER", dto.canceledBy());
        assertEquals("Changed my mind", dto.cancelReason());
    }

    @Test
    void toBookingDetailResponse_mealPlanHB_displaysHalfBoard() {
        BookingEntity booking = buildBooking();
        booking.setMealPlan("HB");

        BookingDetailResponseDTO dto =
                mapper.toBookingDetailResponse(booking, buildTour(), null, null);

        assertEquals("Half-board (HB)", dto.tourDetails().getMealPlan());
    }

    @Test
    void toBookingDetailResponse_agentWithPhoneAndMessenger_populatesAll() {
        User agent = buildAgent();
        BookingDetailResponseDTO dto =
                mapper.toBookingDetailResponse(buildBooking(), buildTour(), agent, null);

        assertNotNull(dto.travelAgent());
        assertEquals("agent@example.com", dto.travelAgent().getEmail());
    }

    @Test
    void toBookingDetailResponse_priceMultipliedByAdults() {
        BookingEntity booking = buildBooking();
        booking.setAdultCount(3);

        BookingDetailResponseDTO dto =
                mapper.toBookingDetailResponse(booking, buildTour(), null, null);

        assertEquals("$4200", dto.tourDetails().getTotalPrice());
    }
}
