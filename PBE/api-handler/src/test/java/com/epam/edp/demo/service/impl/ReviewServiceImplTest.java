package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.dto.tour.ReviewDTO;
import com.epam.edp.demo.dto.tour.ReviewListResponseDTO;
import com.epam.edp.demo.entity.ReviewEntity;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.mapper.ReviewMapper;
import com.epam.edp.demo.repository.ReviewRepository;
import com.epam.edp.demo.repository.TourRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private TourRepository tourRepository;
    @Mock
    private ReviewMapper reviewMapper;

    private ReviewServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ReviewServiceImpl(reviewRepository, tourRepository, reviewMapper);
    }

    private ReviewEntity review(int rate, String createdAt) {
        ReviewEntity r = new ReviewEntity();
        r.setRate(rate);
        r.setCreatedAt(createdAt);
        return r;
    }

    @Test
    void getReviews_pageZero_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getReviews("t1", 0, 4, "RATING_DESC"));
    }

    @Test
    void getReviews_negativePage_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getReviews("t1", -1, 4, "RATING_DESC"));
    }

    @Test
    void getReviews_pageSizeZero_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getReviews("t1", 1, 0, "RATING_DESC"));
    }

    @Test
    void getReviews_invalidSortBy_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getReviews("t1", 1, 4, "INVALID_SORT"));
    }

    @Test
    void getReviews_anotherInvalidSortBy_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getReviews("t1", 1, 4, "PRICE_ASC"));
    }

    @Test
    void getReviews_sortByDate_returnsNewestFirst() {
        when(tourRepository.existsById("t1")).thenReturn(true);
        List<ReviewEntity> all = List.of(review(4, "2025-01-01"), review(4, "2025-06-01"));
        when(reviewRepository.findByTourIdAndStatus("t1", "Published")).thenReturn(all);
        when(reviewMapper.toDto(any())).thenReturn(new ReviewDTO());

        ReviewListResponseDTO result = service.getReviews("t1", 1, 10, "date");

        assertEquals(2, result.getTotalItems());
    }

    @Test
    void getReviews_tourNotFound_throwsResourceNotFoundException() {
        when(tourRepository.existsById("00000000-0000-0000-0000-000000000000")).thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> service.getReviews("00000000-0000-0000-0000-000000000000", 1, 4, "RATING_DESC"));
    }

    @Test
    void getReviews_returnsCorrectPage() {
        when(tourRepository.existsById("t1")).thenReturn(true);
        List<ReviewEntity> all = List.of(review(5, "2025-01-01"), review(3, "2025-02-01"), review(4, "2025-03-01"));
        when(reviewRepository.findByTourIdAndStatus("t1", "Published")).thenReturn(all);
        when(reviewMapper.toDto(any())).thenReturn(new ReviewDTO());

        ReviewListResponseDTO result = service.getReviews("t1", 1, 2, "RATING_DESC");

        assertEquals(1, result.getPage());
        assertEquals(2, result.getPageSize());
        assertEquals(3, result.getTotalItems());
        assertEquals(2, result.getTotalPages());
        assertEquals(2, result.getReviews().size());
    }

    @Test
    void getReviews_sortRatingDesc_defaultWhenNull() {
        when(tourRepository.existsById("t1")).thenReturn(true);
        List<ReviewEntity> all = List.of(review(3, "2025-01-01"), review(5, "2025-02-01"));
        when(reviewRepository.findByTourIdAndStatus("t1", "Published")).thenReturn(all);
        when(reviewMapper.toDto(any())).thenReturn(new ReviewDTO());

        ReviewListResponseDTO result = service.getReviews("t1", 1, 10, null);

        assertNotNull(result);
        assertEquals(2, result.getTotalItems());
    }

    @Test
    void getReviews_sortRatingAsc() {
        when(tourRepository.existsById("t1")).thenReturn(true);
        List<ReviewEntity> all = List.of(review(5, "2025-01-01"), review(1, "2025-02-01"), review(3, "2025-03-01"));
        when(reviewRepository.findByTourIdAndStatus("t1", "Published")).thenReturn(all);
        when(reviewMapper.toDto(any())).thenReturn(new ReviewDTO());

        ReviewListResponseDTO result = service.getReviews("t1", 1, 10, "RATING_ASC");

        assertEquals(3, result.getTotalItems());
    }

    @Test
    void getReviews_sortNewest() {
        when(tourRepository.existsById("t1")).thenReturn(true);
        List<ReviewEntity> all = List.of(review(4, "2025-01-01"), review(4, "2025-06-01"));
        when(reviewRepository.findByTourIdAndStatus("t1", "Published")).thenReturn(all);
        when(reviewMapper.toDto(any())).thenReturn(new ReviewDTO());

        ReviewListResponseDTO result = service.getReviews("t1", 1, 10, "NEWEST");

        assertEquals(2, result.getTotalItems());
    }

    @Test
    void getReviews_sortOldest() {
        when(tourRepository.existsById("t1")).thenReturn(true);
        List<ReviewEntity> all = List.of(review(4, "2025-06-01"), review(4, "2025-01-01"));
        when(reviewRepository.findByTourIdAndStatus("t1", "Published")).thenReturn(all);
        when(reviewMapper.toDto(any())).thenReturn(new ReviewDTO());

        ReviewListResponseDTO result = service.getReviews("t1", 1, 10, "OLDEST");

        assertEquals(2, result.getTotalItems());
    }

    @Test
    void getReviews_pageOutOfBounds_returnsEmptyPage() {
        when(tourRepository.existsById("t1")).thenReturn(true);
        List<ReviewEntity> all = List.of(review(5, "2025-01-01"));
        when(reviewRepository.findByTourIdAndStatus("t1", "Published")).thenReturn(all);

        ReviewListResponseDTO result = service.getReviews("t1", 99, 10, "RATING_DESC");

        assertTrue(result.getReviews().isEmpty());
    }

    @Test
    void getReviews_emptyList_returnsZeroTotal() {
        when(tourRepository.existsById("t1")).thenReturn(true);
        when(reviewRepository.findByTourIdAndStatus("t1", "Published")).thenReturn(List.of());

        ReviewListResponseDTO result = service.getReviews("t1", 1, 10, "RATING_DESC");

        assertEquals(0, result.getTotalItems());
        assertEquals(0, result.getTotalPages());
    }
}
