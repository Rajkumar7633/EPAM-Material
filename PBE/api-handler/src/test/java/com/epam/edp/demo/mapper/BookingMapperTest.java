package com.epam.edp.demo.mapper;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.booking.BookedTourDTO;
import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.entity.TourEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BookingMapperTest {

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
        b.setDocumentCount(3);
        b.setPersonalDetails(List.of(Map.of("firstName", "John", "lastName", "Doe")));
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
        return new User("agent@example.com", "hash", "Agent", "Smith", Role.TRAVEL_AGENT);
    }

    @Test
    void toBookedTourDto_withAllData_populatesFields() {
        BookedTourDTO dto = mapper.toBookedTourDto(buildBooking(), buildTour(), buildAgent(), null);

        assertEquals("b1", dto.getId());
        assertEquals("BOOKED", dto.getState());
        assertEquals("Paris Adventure", dto.getName());
        assertEquals("Paris, France", dto.getDestination());
        assertNotNull(dto.getTourDetails());
        assertNotNull(dto.getTravelAgent());
        assertEquals("Agent Smith", dto.getTravelAgent().getName());
        assertEquals("agent@example.com", dto.getTravelAgent().getEmail());
        assertNotNull(dto.getFreeCancelation());
    }

    @Test
    void toBookedTourDto_nullTour_returnsMinimalDto() {
        BookedTourDTO dto = mapper.toBookedTourDto(buildBooking(), null, null, null);

        assertEquals("b1", dto.getId());
        assertEquals("BOOKED", dto.getState());
        assertNull(dto.getName());
    }

    @Test
    void toBookedTourDto_nullAgent_travelAgentIsNull() {
        BookedTourDTO dto = mapper.toBookedTourDto(buildBooking(), buildTour(), null, null);

        assertNull(dto.getTravelAgent());
    }

    @Test
    void toBookedTourDto_tourWithNoImages_imageUrlIsNull() {
        TourEntity tour = buildTour();
        tour.setImageUrls(Collections.emptyList());

        BookedTourDTO dto = mapper.toBookedTourDto(buildBooking(), tour, null, null);

        assertNull(dto.getTourImageUrl());
    }

    @Test
    void toBookedTourDto_mealPlanBB_displaysBreakfast() {
        BookedTourDTO dto = mapper.toBookedTourDto(buildBooking(), buildTour(), null, null);

        assertEquals("Breakfast (BB)", dto.getTourDetails().getMealPlan());
    }

    @Test
    void toBookedTourDto_unknownMealPlan_usesRawCode() {
        BookingEntity b = buildBooking();
        b.setMealPlan("XY");

        BookedTourDTO dto = mapper.toBookedTourDto(b, buildTour(), null, null);

        assertEquals("XY", dto.getTourDetails().getMealPlan());
    }

    @Test
    void toBookedTourDto_singleAdult_labelIsOneAdult() {
        BookingEntity b = buildBooking();
        b.setAdultCount(1);
        b.setPersonalDetails(null);

        BookedTourDTO dto = mapper.toBookedTourDto(b, buildTour(), null, null);

        assertTrue(dto.getTourDetails().getGuests().contains("1 adult"));
    }

    @Test
    void toBookedTourDto_multipleAdults_labelIsPluralAdults() {
        BookingEntity b = buildBooking();
        b.setAdultCount(3);
        b.setPersonalDetails(null);

        BookedTourDTO dto = mapper.toBookedTourDto(b, buildTour(), null, null);

        assertTrue(dto.getTourDetails().getGuests().contains("3 adults"));
    }

    @Test
    void toBookedTourDto_invalidDate_usesRawDate() {
        BookingEntity b = buildBooking();
        b.setDate("not-a-date");

        BookedTourDTO dto = mapper.toBookedTourDto(b, buildTour(), null, null);

        assertTrue(dto.getTourDetails().getDate().contains("not-a-date"));
    }

    @Test
    void toBookedTourDto_missingPrice_returnsNA() {
        BookingEntity b = buildBooking();
        b.setDuration("30 days");

        BookedTourDTO dto = mapper.toBookedTourDto(b, buildTour(), null, null);

        assertEquals("N/A", dto.getTourDetails().getTotalPrice());
    }

    @Test
    void toBookedTourDto_invalidPrice_returnsRaw() {
        TourEntity tour = buildTour();
        tour.setPrice(Map.of("7 days", "contact us"));

        BookedTourDTO dto = mapper.toBookedTourDto(buildBooking(), tour, null, null);

        assertEquals("contact us", dto.getTourDetails().getTotalPrice());
    }

    @Test
    void toBookedTourDto_withPersonalDetails_showsGuestName() {
        BookedTourDTO dto = mapper.toBookedTourDto(buildBooking(), buildTour(), null, null);

        assertTrue(dto.getTourDetails().getGuests().contains("John Doe"));
    }

    @Test
    void toBookedTourDto_validDate_formatsAsDisplayDate() {
        BookedTourDTO dto = mapper.toBookedTourDto(buildBooking(), buildTour(), null, null);

        assertTrue(dto.getTourDetails().getDate().contains("Jun 1, 2025"));
    }
}
