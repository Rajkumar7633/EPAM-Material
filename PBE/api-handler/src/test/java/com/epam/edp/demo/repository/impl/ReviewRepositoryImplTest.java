package com.epam.edp.demo.repository.impl;

import com.epam.edp.demo.entity.ReviewEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewRepositoryImplTest {

    @Mock
    private MongoTemplate mongoTemplate;

    private ReviewRepositoryImpl reviewRepository;

    @BeforeEach
    void setUp() {
        // Stub count to skip seeding during test
        when(mongoTemplate.count(any(Query.class), eq(ReviewEntity.class))).thenReturn(1L);
        reviewRepository = new ReviewRepositoryImpl(mongoTemplate);
    }

    @Test
    void findByTourId_returnsList() {
        ReviewEntity review = new ReviewEntity();
        review.setId("rev-201");
        review.setTourId("123e4567-e89b-12d3-a456-426614174002");
        review.setAuthorName("David");
        review.setCreatedAt("2026-03-06");
        review.setRate(5);
        review.setReviewContent("Incredible experience!");

        when(mongoTemplate.find(any(Query.class), eq(ReviewEntity.class)))
                .thenReturn(List.of(review));

        List<ReviewEntity> reviews = reviewRepository
                .findByTourId("123e4567-e89b-12d3-a456-426614174002");
        assertEquals(1, reviews.size());
        assertEquals("David", reviews.get(0).getAuthorName());
    }

    @Test
    void findByTourId_nonExistingTour_returnsEmpty() {
        when(mongoTemplate.find(any(Query.class), eq(ReviewEntity.class)))
                .thenReturn(Collections.emptyList());

        List<ReviewEntity> reviews = reviewRepository.findByTourId("non-existing-tour");
        assertTrue(reviews.isEmpty());
    }

    @Test
    void findByTourId_allReviewsHaveRequiredFields() {
        ReviewEntity r = new ReviewEntity();
        r.setId("rev-201");
        r.setTourId("123e4567-e89b-12d3-a456-426614174002");
        r.setAuthorName("David");
        r.setCreatedAt("2026-03-06");
        r.setRate(5);
        r.setReviewContent("Incredible experience!");

        when(mongoTemplate.find(any(Query.class), eq(ReviewEntity.class)))
                .thenReturn(List.of(r));

        List<ReviewEntity> reviews = reviewRepository
                .findByTourId("123e4567-e89b-12d3-a456-426614174002");
        for (ReviewEntity review : reviews) {
            assertNotNull(review.getId());
            assertNotNull(review.getAuthorName());
            assertNotNull(review.getCreatedAt());
            assertNotNull(review.getReviewContent());
            assertTrue(review.getRate() >= 1 && review.getRate() <= 5);
        }
    }
}
