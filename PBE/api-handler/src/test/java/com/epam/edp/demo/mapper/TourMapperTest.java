package com.epam.edp.demo.mapper;

import com.epam.edp.demo.dto.tour.TourDetailsDTO;
import com.epam.edp.demo.dto.tour.TourSummaryDTO;
import com.epam.edp.demo.entity.TourEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TourMapperTest {

    private TourMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TourMapper();
    }

    private TourEntity buildTour() {
        TourEntity t = new TourEntity();
        t.setId("t1");
        t.setName("Paris Adventure");
        t.setDestination("Paris, France");
        t.setRating(4.5);
        t.setReviewCount(20);
        t.setStartDates(List.of("2025-06-01", "2025-07-01"));
        t.setDurations(List.of("7 days", "14 days"));
        t.setMealPlans(List.of("Breakfast (BB)", "All inclusive (AI)"));
        t.setPrice(Map.of("7 days", "$1400", "14 days", "$2500"));
        t.setFreeCancelationDaysBefore(7);
        t.setImageUrls(List.of("http://img.example.com/1.jpg"));
        t.setSummary("A wonderful tour");
        t.setAccommodation("Hotel");
        t.setHotelName("Grand Paris Hotel");
        t.setHotelDescription("Luxury hotel");
        t.setCustomDetails(Map.of("visa", "required"));
        t.setAdultsMaxValue(4);
        t.setChildrenMaxValue(2);
        t.setTotalMaxValue(5);
        t.setMealSupplementsPerDay(Map.of("BB", "$10"));
        return t;
    }

    @Test
    void toSummary_populatesAllFields() {
        TourEntity t = buildTour();
        TourSummaryDTO dto = mapper.toSummary(t);

        assertEquals("t1", dto.getId());
        assertEquals("Paris Adventure", dto.getName());
        assertEquals("Paris, France", dto.getDestination());
        assertEquals("2025-06-01", dto.getStartDate());
        assertEquals(List.of("7 days", "14 days"), dto.getDurations());
        assertEquals(4.5, dto.getRating());
        assertEquals(20, dto.getReviews());
        assertTrue(dto.getPrice().startsWith("from $"));
        assertNotNull(dto.getFreeCancelation());
    }

    @Test
    void toSummary_emptyStartDates_returnsNullDateAndCancelation() {
        TourEntity t = buildTour();
        t.setStartDates(Collections.emptyList());

        TourSummaryDTO dto = mapper.toSummary(t);

        assertNull(dto.getStartDate());
        assertNull(dto.getFreeCancelation());
    }

    @Test
    void toSummary_invalidStartDate_freeCancelationIsNull() {
        TourEntity t = buildTour();
        t.setStartDates(List.of("not-a-date"));

        TourSummaryDTO dto = mapper.toSummary(t);

        assertNull(dto.getFreeCancelation());
    }

    @Test
    void toSummary_minPriceUsesLowestValue() {
        TourEntity t = buildTour();
        t.setPrice(Map.of("7 days", "$1400", "14 days", "$2500"));

        TourSummaryDTO dto = mapper.toSummary(t);

        assertEquals("from $1400 for 1 person", dto.getPrice());
    }

    @Test
    void toDetails_populatesAllFields() {
        TourEntity t = buildTour();
        TourDetailsDTO dto = mapper.toDetails(t);

        assertEquals("t1", dto.getId());
        assertEquals("Paris Adventure", dto.getName());
        assertEquals("Paris, France", dto.getDestination());
        assertEquals(4.5, dto.getRating());
        assertNotNull(dto.getGuestQuantity());
        assertEquals(4, dto.getGuestQuantity().getAdultsMaxValue());
        assertEquals(2, dto.getGuestQuantity().getChildrenMaxValue());
        assertEquals(5, dto.getGuestQuantity().getTotalMaxValue());
    }

    @Test
    void parseDollarAmount_validPrice_returnsInt() {
        assertEquals(1400, mapper.parseDollarAmount("$1400"));
        assertEquals(2500, mapper.parseDollarAmount("$2,500"));
        assertEquals(0, mapper.parseDollarAmount(""));
    }

    @Test
    void parseDollarAmount_invalidPrice_returnsZero() {
        assertEquals(0, mapper.parseDollarAmount("N/A"));
        assertEquals(0, mapper.parseDollarAmount("price on request"));
    }

    @Test
    void toSummary_freeCancelation_computedCorrectly() {
        TourEntity t = buildTour();
        t.setStartDates(List.of("2025-06-01"));
        t.setFreeCancelationDaysBefore(7);

        TourSummaryDTO dto = mapper.toSummary(t);

        assertEquals("2025-05-25", dto.getFreeCancelation());
    }
}
