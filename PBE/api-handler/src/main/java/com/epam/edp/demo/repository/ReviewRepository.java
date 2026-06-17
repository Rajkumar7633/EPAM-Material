package com.epam.edp.demo.repository;

import com.epam.edp.demo.entity.ReviewEntity;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository {
    List<ReviewEntity> findByTourId(String tourId);
    Optional<ReviewEntity> findByBookingId(String bookingId);
    List<ReviewEntity> findByTourIdAndStatus(String tourId, String status);
    List<ReviewEntity> findAll();
    List<ReviewEntity> findByRate(int rate);
    Optional<ReviewEntity> findById(String id);
    ReviewEntity save(ReviewEntity review);
}
