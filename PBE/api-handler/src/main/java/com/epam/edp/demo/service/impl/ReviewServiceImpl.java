package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.dto.tour.ReviewDTO;
import com.epam.edp.demo.dto.tour.ReviewListResponseDTO;
import com.epam.edp.demo.entity.ReviewEntity;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.mapper.ReviewMapper;
import com.epam.edp.demo.repository.ReviewRepository;
import com.epam.edp.demo.repository.TourRepository;
import com.epam.edp.demo.service.ReviewService;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final TourRepository tourRepository;
    private final ReviewMapper reviewMapper;

    public ReviewServiceImpl(ReviewRepository reviewRepository,
                             TourRepository tourRepository,
                             ReviewMapper reviewMapper) {
        this.reviewRepository = reviewRepository;
        this.tourRepository = tourRepository;
        this.reviewMapper = reviewMapper;
    }

    @Override
    public ReviewListResponseDTO getReviews(String tourId, int page, int pageSize, String sortBy) {
        if (page < 1) {
            throw new IllegalArgumentException("Page number must be 1 or greater, got: " + page);
        }
        if (pageSize < 1) {
            throw new IllegalArgumentException("Page size must be 1 or greater, got: " + pageSize);
        }
        if (sortBy != null) {
            java.util.Set<String> allowedSort = java.util.Set.of(
                    "RATING_DESC", "RATING_ASC", "NEWEST", "OLDEST", "date");
            if (!allowedSort.contains(sortBy)) {
                throw new IllegalArgumentException(
                        "Invalid sortBy value: '" + sortBy + "'. Allowed values: RATING_DESC, RATING_ASC, NEWEST, OLDEST, date");
            }
        }
        if (!tourRepository.existsById(tourId)) {
            throw new ResourceNotFoundException("Tour not found: " + tourId);
        }
        List<ReviewEntity> all = reviewRepository.findByTourIdAndStatus(tourId, "Published");
        all = sort(all, sortBy);

        int total = all.size();
        int totalPages = (int) Math.ceil((double) total / pageSize);
        int from = Math.min((page - 1) * pageSize, total);
        int to = Math.min(from + pageSize, total);

        List<ReviewDTO> paginated = all.subList(from, to).stream()
                .map(reviewMapper::toDto)
                .collect(Collectors.toList());

        return new ReviewListResponseDTO(paginated, page, pageSize, totalPages, total);
    }

    private List<ReviewEntity> sort(List<ReviewEntity> list, String sortBy) {
        if (sortBy == null) {
            sortBy = "RATING_DESC";
        }
        return switch (sortBy) {
            case "RATING_ASC"        -> list.stream().sorted(Comparator.comparingInt(ReviewEntity::getRate)).collect(Collectors.toList());
            case "NEWEST", "date"    -> list.stream().sorted(Comparator.comparing(ReviewEntity::getCreatedAt).reversed()).collect(Collectors.toList());
            case "OLDEST"            -> list.stream().sorted(Comparator.comparing(ReviewEntity::getCreatedAt)).collect(Collectors.toList());
            default                  -> list.stream().sorted(Comparator.comparingInt(ReviewEntity::getRate).reversed()).collect(Collectors.toList());
        };
    }
}
