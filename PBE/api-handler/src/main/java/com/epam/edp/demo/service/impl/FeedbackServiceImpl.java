package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.feedback.FeedbackRequestDTO;
import com.epam.edp.demo.dto.feedback.FeedbackResponseDTO;
import com.epam.edp.demo.dto.moderation.ModerationRequest;
import com.epam.edp.demo.dto.moderation.ModerationResult;
import com.epam.edp.demo.dto.moderation.ModerationStatus;
import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.entity.ReviewEntity;
import com.epam.edp.demo.event.FeedbackUpdatedEvent;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.repository.BookingRepository;
import com.epam.edp.demo.repository.ReviewRepository;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.AIModerationService;
import com.epam.edp.demo.service.FeedbackService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    private static final String STATE_STARTED = "STARTED";
    private static final String STATE_FINISHED = "FINISHED";

    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final AIModerationService aiModerationService;

    public FeedbackServiceImpl(BookingRepository bookingRepository,
                               ReviewRepository reviewRepository,
                               UserRepository userRepository,
                               ApplicationEventPublisher eventPublisher,
                               AIModerationService aiModerationService) {
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
        this.aiModerationService = aiModerationService;
    }

    @Override
    public FeedbackResponseDTO submitFeedback(String bookingId, String currentUserId, FeedbackRequestDTO request) {
        BookingEntity booking = findOwnedBooking(bookingId, currentUserId);
        assertStateForCreate(booking.getState());

        if (reviewRepository.findByBookingId(bookingId).isPresent()) {
            throw new IllegalStateException("Feedback already exists for this booking. Use update endpoint instead.");
        }

        int rate = validatedRate(request);
        String comment = normalizeComment(request.getReviewContent());
        validateCommentRule(rate, comment);

        // AI-based moderation
        ModerationResult moderationResult = moderateContentWithAI(comment);

        ReviewEntity review = new ReviewEntity();
        review.setId(UUID.randomUUID().toString());
        review.setBookingId(bookingId);
        review.setTourId(booking.getTourId());
        review.setAuthorUserId(currentUserId);
        review.setAuthorName(resolveAuthorName(currentUserId));
        review.setAuthorImageUrl(resolveAuthorImageUrl(currentUserId));
        review.setCreatedAt(nowUtc());
        review.setUpdatedAt(nowUtc());
        review.setRate(rate);
        review.setReviewContent(comment);
        
        // Set moderation details
        applyModerationResult(review, moderationResult);

        ReviewEntity saved = reviewRepository.save(review);
        eventPublisher.publishEvent(new FeedbackUpdatedEvent(
                bookingId,
                booking.getTourId(),
                saved.getId(),
                "CREATED"
        ));

        return toResponse(saved);
    }

    @Override
    public FeedbackResponseDTO updateFeedback(String bookingId, String currentUserId, FeedbackRequestDTO request) {
        BookingEntity booking = findOwnedBooking(bookingId, currentUserId);
        assertStateForFinished(booking.getState(), "update");

        ReviewEntity review = reviewRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found for booking: " + bookingId));

        String authorUserId = review.getAuthorUserId();
        if (authorUserId != null && !authorUserId.equals(currentUserId)) {
            throw new AccessDeniedException("You can update only your own feedback");
        }

        int rate = validatedRate(request);
        String comment = normalizeComment(request.getReviewContent());
        validateCommentRule(rate, comment);

        // AI-based moderation
        ModerationResult moderationResult = moderateContentWithAI(comment);

        review.setRate(rate);
        review.setReviewContent(comment);
        review.setUpdatedAt(nowUtc());
        
        // Set moderation details
        applyModerationResult(review, moderationResult);

        ReviewEntity saved = reviewRepository.save(review);
        eventPublisher.publishEvent(new FeedbackUpdatedEvent(
                bookingId,
                booking.getTourId(),
                saved.getId(),
                "UPDATED"
        ));

        return toResponse(saved);
    }

    @Override
    public FeedbackResponseDTO getFeedback(String bookingId, String currentUserId) {
        BookingEntity booking = findOwnedBooking(bookingId, currentUserId);
        assertStateForFinished(booking.getState(), "view");

        ReviewEntity review = reviewRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found for booking: " + bookingId));

        return toResponse(review);
    }

    private BookingEntity findOwnedBooking(String bookingId, String currentUserId) {
        BookingEntity booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));

        if (!currentUserId.equals(booking.getUserId())) {
            throw new AccessDeniedException("Only booking owner can access feedback");
        }

        return booking;
    }

    private void assertStateForCreate(String state) {
        if (!STATE_STARTED.equals(state) && !STATE_FINISHED.equals(state)) {
            throw new IllegalStateException("Feedback can be submitted only when booking is in STARTED or FINISHED state");
        }
    }

    private void assertStateForFinished(String state, String action) {
        if (!STATE_STARTED.equals(state) && !STATE_FINISHED.equals(state)) {
            throw new IllegalStateException("Feedback can be " + action + " only for STARTED or FINISHED bookings");
        }
    }

    private int validatedRate(FeedbackRequestDTO request) {
        if (request == null || request.getRate() == null) {
            throw new IllegalArgumentException("Star rating is mandatory");
        }
        return request.getRate();
    }

    private void validateCommentRule(int rate, String comment) {
        if (rate <= 3 && (comment == null || comment.isBlank())) {
            throw new IllegalArgumentException("Comment is mandatory for ratings from 1 to 3 stars");
        }
    }

    private String normalizeComment(String comment) {
        if (comment == null) {
            return null;
        }
        String normalized = comment.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private String resolveAuthorName(String currentUserId) {
        Optional<User> user = userRepository.findById(currentUserId);
        if (user.isEmpty()) {
            return "Customer";
        }
        return user.get().fullName();
    }

    private String resolveAuthorImageUrl(String currentUserId) {
        return userRepository.findById(currentUserId)
                .map(User::getPhotoUrl)
                .orElse(null);
    }

    private String nowUtc() {
        return LocalDateTime.now(ZoneOffset.UTC).toString() + "Z";
    }

    private FeedbackResponseDTO toResponse(ReviewEntity review) {
        FeedbackResponseDTO dto = new FeedbackResponseDTO();
        dto.setBookingId(review.getBookingId());
        dto.setTourId(review.getTourId());
        dto.setAuthorName(review.getAuthorName());
        dto.setCreatedAt(review.getCreatedAt());
        dto.setUpdatedAt(review.getUpdatedAt());
        dto.setRate(review.getRate());
        dto.setReviewContent(review.getReviewContent());
        dto.setFlaggedForModeration(review.isFlaggedForModeration());
        dto.setStatus(review.getStatus());
        dto.setModerationStatus(review.getModerationStatus());
        
        // Only include moderation reason if flagged or error
        if ("FLAGGED".equals(review.getModerationStatus()) || "ERROR".equals(review.getModerationStatus())) {
            dto.setModerationReason(review.getModerationReason());
        }
        
        return dto;
    }

    private ModerationResult moderateContentWithAI(String content) {
        if (content == null || content.isBlank()) {
            return ModerationResult.approved("No content to moderate");
        }

        ModerationRequest moderationRequest = new ModerationRequest(content);
        return aiModerationService.moderateContent(moderationRequest);
    }

    private void applyModerationResult(ReviewEntity review, ModerationResult moderationResult) {
        review.setModerationStatus(moderationResult.getStatus().name());
        review.setModerationReason(moderationResult.getReason());
        review.setModeratedAt(nowUtc());

        if (moderationResult.getStatus() == ModerationStatus.APPROVED) {
            review.setFlaggedForModeration(false);
            review.setStatus("Published");
        } else if (moderationResult.getStatus() == ModerationStatus.FLAGGED) {
            review.setFlaggedForModeration(true);
            review.setStatus("Pending");
        } else if (moderationResult.getStatus() == ModerationStatus.ERROR) {
            // On error, allow submission but flag for manual review
            review.setFlaggedForModeration(true);
            review.setStatus("Pending");
        }
    }
}
