package com.epam.edp.demo.controller;

import com.epam.edp.demo.entity.ReviewEntity;
import com.epam.edp.demo.repository.ReviewRepository;
import com.epam.edp.demo.repository.TourRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Admin-only endpoints for Feedback Moderation (US: Feedback Moderation by Admin).
 * Requires ADMIN role.
 */
@RestController
@RequestMapping("/admin/reviews")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin – Feedback Moderation", description = "Manage review visibility and moderation status.")
public class AdminReviewController {

    private static final Logger log = LoggerFactory.getLogger(AdminReviewController.class);

    private final ReviewRepository reviewRepository;
    private final TourRepository tourRepository;

    public AdminReviewController(ReviewRepository reviewRepository, TourRepository tourRepository) {
        this.reviewRepository = reviewRepository;
        this.tourRepository = tourRepository;
    }

    /**
     * GET /api/v1/admin/reviews?rating=&amp;tourId=
     * Returns all reviews (Published, Hidden, Flagged) with optional filters.
     * Each review is enriched with tourName resolved from TourRepository.
     */
    @Operation(summary = "List all feedback for moderation", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllReviews(
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String tourId) {

        List<ReviewEntity> reviews;
        if (rating != null) {
            reviews = reviewRepository.findByRate(rating);
        } else {
            reviews = reviewRepository.findAll();
        }

        // Client-side tourId filter (small dataset)
        if (tourId != null && !tourId.isBlank()) {
            reviews = reviews.stream()
                    .filter(r -> tourId.equals(r.getTourId()))
                    .toList();
        }

        List<Map<String, Object>> enriched = reviews.stream().map(r -> {
            String name = tourRepository.findById(r.getTourId())
                    .map(t -> t.getName())
                    .orElse(null);
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("tourId", r.getTourId());
            m.put("tourName", name);
            m.put("authorName", r.getAuthorName());
            m.put("authorImageUrl", r.getAuthorImageUrl());
            m.put("createdAt", r.getCreatedAt());
            m.put("rate", r.getRate());
            m.put("reviewContent", r.getReviewContent());
            m.put("status", r.getStatus());
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(enriched);
    }

    /**
     * PATCH /api/v1/admin/reviews/{id}/status
     * Body: { "status": "Published" | "Hidden" | "Flagged" }
     */
    @Operation(summary = "Update review visibility status", security = @SecurityRequirement(name = "bearerAuth"))
    @PatchMapping("/{id}/status")
    public ResponseEntity<Object> updateStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {

        String newStatus = body.get("status");
        if (newStatus == null || !List.of("Published", "Hidden", "Flagged").contains(newStatus)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "status must be one of: Published, Hidden, Flagged"));
        }

        ReviewEntity review = reviewRepository.findById(id)
                .orElse(null);

        if (review == null) {
            return ResponseEntity.notFound().build();
        }

        String oldStatus = review.getStatus();
        review.setStatus(newStatus);
        reviewRepository.save(review);

        log.info("Admin moderation: review {} status changed {} → {}", id, oldStatus, newStatus);

        return ResponseEntity.ok(review);
    }
}

