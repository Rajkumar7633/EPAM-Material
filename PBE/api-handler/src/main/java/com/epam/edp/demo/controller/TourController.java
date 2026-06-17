package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.tour.DestinationListResponseDTO;
import com.epam.edp.demo.dto.tour.ReviewListResponseDTO;
import com.epam.edp.demo.dto.tour.TourDetailsDTO;
import com.epam.edp.demo.dto.tour.TourListResponseDTO;
import com.epam.edp.demo.service.ReviewService;
import com.epam.edp.demo.service.TourService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tours")
@Tag(name = "Tours", description = "Endpoints related to tours.")
public class TourController {

    private final TourService tourService;
    private final ReviewService reviewService;

    public TourController(TourService tourService, ReviewService reviewService) {
        this.tourService = tourService;
        this.reviewService = reviewService;
    }

    @Operation(summary = "Get a list of destinations based on a query parameter (User Story 4)")
    @GetMapping("/destinations")
    public ResponseEntity<DestinationListResponseDTO> getDestinations(
            @RequestParam String destination) {
        return ResponseEntity.ok(tourService.getDestinations(destination));
    }

    @Operation(summary = "Get a paginated list of available tours (User Story 4)")
    @GetMapping("/available")
    public ResponseEntity<TourListResponseDTO> getAvailableTours(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int pageSize,
            @RequestParam(defaultValue = "Any destination") String destination,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String duration,
            @RequestParam(defaultValue = "1") int adults,
            @RequestParam(defaultValue = "0") int children,
            @RequestParam(required = false) String mealPlan,
            @RequestParam(required = false) String tourType,
            @RequestParam(defaultValue = "RATING_DESC") String sortBy) {

        return ResponseEntity.ok(tourService.getAvailableTours(page, pageSize, destination,
                startDate, duration, adults, children, mealPlan, tourType, sortBy));
    }

    @Operation(summary = "Get detailed information on a selected tour (User Story 5)")
    @GetMapping("/{id}")
    public ResponseEntity<TourDetailsDTO> getTourById(@PathVariable String id) {
        return ResponseEntity.ok(tourService.getTourById(id));
    }

    @Operation(summary = "Get customer reviews for a specific tour (User Story 5)")
    @GetMapping("/{id}/reviews")
    public ResponseEntity<ReviewListResponseDTO> getReviews(
            @PathVariable String id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "4") int pageSize,
            @RequestParam(defaultValue = "RATING_DESC") String sortBy) {

        return ResponseEntity.ok(reviewService.getReviews(id, page, pageSize, sortBy));
    }
}
