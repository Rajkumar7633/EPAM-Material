package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.tour.ReviewListResponseDTO;

public interface ReviewService {
    ReviewListResponseDTO getReviews(String tourId, int page, int pageSize, String sortBy);
}
