package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.dto.tour.DestinationListResponseDTO;
import com.epam.edp.demo.dto.tour.TourDetailsDTO;
import com.epam.edp.demo.dto.tour.TourListResponseDTO;
import com.epam.edp.demo.dto.tour.TourSummaryDTO;
import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.mapper.TourMapper;
import com.epam.edp.demo.repository.TourRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TourServiceImplTest {

    @Mock
    private TourRepository tourRepository;
    @Mock
    private TourMapper tourMapper;

    private TourServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TourServiceImpl(tourRepository, tourMapper);
    }

    private TourEntity buildTour(String id, String destination, double rating, String tourType) {
        TourEntity t = new TourEntity();
        t.setId(id);
        t.setDestination(destination);
        t.setRating(rating);
        t.setTourType(tourType);
        t.setStartDates(List.of("2025-06-01"));
        t.setDurations(List.of("7 days"));
        t.setMealPlans(List.of("Breakfast (BB)"));
        t.setAdultsMaxValue(4);
        t.setChildrenMaxValue(2);
        t.setTotalMaxValue(5);
        t.setPrice(Map.of("7 days", "$1400"));
        t.setImageUrls(Collections.emptyList());
        return t;
    }

    @Test
    void getDestinations_injectionPattern_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getDestinations("' OR '1'='1'; DROP TABLE users; --"));
    }

    @Test
    void getDestinations_singleQuote_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getDestinations("Par'is"));
    }

    @Test
    void getAvailableTours_pageZero_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getAvailableTours(0, 6, null, null, null, 1, 0, null, null, null));
    }

    @Test
    void getAvailableTours_negativePage_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getAvailableTours(-1, 6, null, null, null, 1, 0, null, null, null));
    }

    @Test
    void getAvailableTours_pageSizeZero_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getAvailableTours(1, 0, null, null, null, 1, 0, null, null, null));
    }

    @Test
    void getAvailableTours_invalidMealPlan_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getAvailableTours(1, 10, null, null, null, 1, 0, "INVALID_PLAN", null, null));
    }

    @Test
    void getAvailableTours_invalidTourType_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getAvailableTours(1, 10, null, null, null, 1, 0, null, "INVALID_TYPE", null));
    }

    @Test
    void getAvailableTours_invalidSortBy_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getAvailableTours(1, 10, null, null, null, 1, 0, null, null, "INVALID_SORT"));
    }

    @Test
    void getAvailableTours_injectionInDestination_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getAvailableTours(1, 10, "' OR '1'='1'", null, null, 1, 0, null, null, null));
    }

    @Test
    void getDestinations_queryTooShort_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> service.getDestinations("Pa"));
    }

    @Test
    void getDestinations_nullQuery_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> service.getDestinations(null));
    }

    @Test
    void getDestinations_validQuery_returnsMatchingDestinations() {
        when(tourRepository.findAll()).thenReturn(List.of(
                buildTour("1", "Paris, France", 4.5, "beach"),
                buildTour("2", "Barcelona, Spain", 4.0, "city"),
                buildTour("3", "Rome, Italy", 4.2, "culture")
        ));

        DestinationListResponseDTO result = service.getDestinations("Par");

        assertEquals(1, result.getDestinations().size());
        assertTrue(result.getDestinations().contains("Paris, France"));
    }

    @Test
    void getDestinations_caseInsensitive() {
        when(tourRepository.findAll()).thenReturn(List.of(
                buildTour("1", "Paris, France", 4.5, "city")
        ));

        DestinationListResponseDTO result = service.getDestinations("paris");

        assertEquals(1, result.getDestinations().size());
    }

    @Test
    void getAvailableTours_noFilters_returnsAllPaginated() {
        List<TourEntity> tours = List.of(
                buildTour("1", "Paris", 4.5, "city"),
                buildTour("2", "Berlin", 4.0, "city"),
                buildTour("3", "Rome", 4.2, "culture")
        );
        when(tourRepository.findAll()).thenReturn(tours);
        when(tourMapper.toSummary(any())).thenReturn(new TourSummaryDTO());

        TourListResponseDTO result = service.getAvailableTours(1, 2, null, null, null, 1, 0, null, null, null);

        assertEquals(3, result.getTotalItems());
        assertEquals(2, result.getTours().size());
    }

    @Test
    void getAvailableTours_filterByDestination() {
        when(tourRepository.findAll()).thenReturn(List.of(
                buildTour("1", "Paris, France", 4.5, "city"),
                buildTour("2", "Barcelona, Spain", 4.0, "city")
        ));
        when(tourMapper.toSummary(any())).thenReturn(new TourSummaryDTO());

        TourListResponseDTO result = service.getAvailableTours(1, 10, "Paris", null, null, 1, 0, null, null, null);

        assertEquals(1, result.getTotalItems());
    }

    @Test
    void getAvailableTours_anyDestinationFilter_returnsAll() {
        when(tourRepository.findAll()).thenReturn(List.of(
                buildTour("1", "Paris", 4.5, "city"),
                buildTour("2", "Berlin", 4.0, "city")
        ));
        when(tourMapper.toSummary(any())).thenReturn(new TourSummaryDTO());

        TourListResponseDTO result = service.getAvailableTours(1, 10, "Any destination", null, null, 1, 0, null, null, null);

        assertEquals(2, result.getTotalItems());
    }

    @Test
    void getAvailableTours_filterByDuration() {
        TourEntity t1 = buildTour("1", "Paris", 4.5, "city");
        t1.setDurations(List.of("7 days"));
        TourEntity t2 = buildTour("2", "Berlin", 4.0, "city");
        t2.setDurations(List.of("14 days"));
        when(tourRepository.findAll()).thenReturn(List.of(t1, t2));
        when(tourMapper.toSummary(any())).thenReturn(new TourSummaryDTO());

        TourListResponseDTO result = service.getAvailableTours(1, 10, null, null, "7 days", 1, 0, null, null, null);

        assertEquals(1, result.getTotalItems());
    }

    @Test
    void getAvailableTours_filterByMealPlan() {
        TourEntity t1 = buildTour("1", "Paris", 4.5, "city");
        t1.setMealPlans(List.of("Breakfast (BB)", "All inclusive (AI)"));
        TourEntity t2 = buildTour("2", "Berlin", 4.0, "city");
        t2.setMealPlans(List.of("Half-board (HB)"));
        when(tourRepository.findAll()).thenReturn(List.of(t1, t2));
        when(tourMapper.toSummary(any())).thenReturn(new TourSummaryDTO());

        TourListResponseDTO result = service.getAvailableTours(1, 10, null, null, null, 1, 0, "BB", null, null);

        assertEquals(1, result.getTotalItems());
    }

    @Test
    void getAvailableTours_filterByTourType() {
        when(tourRepository.findAll()).thenReturn(List.of(
                buildTour("1", "Paris", 4.5, "HIKE"),
                buildTour("2", "Maldives", 4.8, "RESORT")
        ));
        when(tourMapper.toSummary(any())).thenReturn(new TourSummaryDTO());

        TourListResponseDTO result = service.getAvailableTours(1, 10, null, null, null, 1, 0, null, "RESORT", null);

        assertEquals(1, result.getTotalItems());
    }

    @Test
    void getAvailableTours_guestCountExceedsCapacity_filtered() {
        TourEntity t = buildTour("1", "Paris", 4.5, "city");
        t.setAdultsMaxValue(2);
        t.setChildrenMaxValue(1);
        t.setTotalMaxValue(3);
        when(tourRepository.findAll()).thenReturn(List.of(t));

        TourListResponseDTO result = service.getAvailableTours(1, 10, null, null, null, 5, 0, null, null, null);

        assertEquals(0, result.getTotalItems());
    }

    @Test
    void getAvailableTours_sortRatingAsc() {
        when(tourRepository.findAll()).thenReturn(List.of(
                buildTour("1", "Paris", 4.5, "city"),
                buildTour("2", "Berlin", 3.0, "city")
        ));
        when(tourMapper.toSummary(any())).thenReturn(new TourSummaryDTO());

        TourListResponseDTO result = service.getAvailableTours(1, 10, null, null, null, 1, 0, null, null, "RATING_ASC");

        assertEquals(2, result.getTotalItems());
    }

    @Test
    void getAvailableTours_sortPriceAsc() {
        TourEntity t1 = buildTour("1", "Paris", 4.5, "city");
        t1.setPrice(Map.of("7 days", "$2000"));
        TourEntity t2 = buildTour("2", "Berlin", 4.0, "city");
        t2.setPrice(Map.of("7 days", "$1000"));
        when(tourRepository.findAll()).thenReturn(List.of(t1, t2));
        when(tourMapper.toSummary(any())).thenReturn(new TourSummaryDTO());
        when(tourMapper.parseDollarAmount("$2000")).thenReturn(2000);
        when(tourMapper.parseDollarAmount("$1000")).thenReturn(1000);

        TourListResponseDTO result = service.getAvailableTours(1, 10, null, null, null, 1, 0, null, null, "PRICE_ASC");

        assertEquals(2, result.getTotalItems());
    }

    @Test
    void getAvailableTours_sortPriceDesc() {
        TourEntity t1 = buildTour("1", "Paris", 4.5, "city");
        t1.setPrice(Map.of("7 days", "$2000"));
        TourEntity t2 = buildTour("2", "Berlin", 4.0, "city");
        t2.setPrice(Map.of("7 days", "$1000"));
        when(tourRepository.findAll()).thenReturn(List.of(t1, t2));
        when(tourMapper.toSummary(any())).thenReturn(new TourSummaryDTO());
        when(tourMapper.parseDollarAmount("$2000")).thenReturn(2000);
        when(tourMapper.parseDollarAmount("$1000")).thenReturn(1000);

        TourListResponseDTO result = service.getAvailableTours(1, 10, null, null, null, 1, 0, null, null, "PRICE_DESC");

        assertEquals(2, result.getTotalItems());
    }

    @Test
    void getAvailableTours_emptyResult_totalPagesIsOne() {
        when(tourRepository.findAll()).thenReturn(Collections.emptyList());

        TourListResponseDTO result = service.getAvailableTours(1, 10, null, null, null, 1, 0, null, null, null);

        assertEquals(0, result.getTotalItems());
        assertEquals(1, result.getTotalPages());
    }

    @Test
    void getTourById_found_returnsDetails() {
        TourEntity t = buildTour("t1", "Paris", 4.5, "city");
        when(tourRepository.findById("t1")).thenReturn(Optional.of(t));
        when(tourMapper.toDetails(t)).thenReturn(new TourDetailsDTO());

        TourDetailsDTO result = service.getTourById("t1");

        assertNotNull(result);
    }

    @Test
    void getTourById_notFound_throwsResourceNotFoundException() {
        when(tourRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getTourById("missing"));
    }

    @Test
    void getAvailableTours_filterByStartDate() {
        TourEntity t1 = buildTour("1", "Paris", 4.5, "city");
        t1.setStartDates(List.of("2025-08-01"));
        TourEntity t2 = buildTour("2", "Berlin", 4.0, "city");
        t2.setStartDates(List.of("2024-01-01"));
        when(tourRepository.findAll()).thenReturn(List.of(t1, t2));
        when(tourMapper.toSummary(any())).thenReturn(new TourSummaryDTO());

        TourListResponseDTO result = service.getAvailableTours(1, 10, null, "2025-06-01", null, 1, 0, null, null, null);

        assertEquals(1, result.getTotalItems());
    }
}
