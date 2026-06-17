package com.epam.edp.demo.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.epam.edp.demo.dto.booking.BookedTourListResponseDTO;
import com.epam.edp.demo.dto.booking.BookingDetailResponseDTO;
import com.epam.edp.demo.dto.booking.CancelBookingRequestDTO;
import com.epam.edp.demo.dto.booking.CancelBookingResponseDTO;
import com.epam.edp.demo.dto.booking.ChangeRequestResponseDTO;
import com.epam.edp.demo.dto.booking.ConfirmBookingResponseDTO;
import com.epam.edp.demo.dto.booking.CreateChangeRequestDTO;
import com.epam.edp.demo.dto.booking.CreateBookingRequestDetailsDTO;
import com.epam.edp.demo.dto.booking.CreateBookingResponseDetailsDTO;
import com.epam.edp.demo.dto.booking.DocumentUploadResponseDTO;
import com.epam.edp.demo.dto.booking.DocumentViewDTO;
import com.epam.edp.demo.dto.booking.UpdateBookingRequestDTO;
import com.epam.edp.demo.dto.booking.UpdateBookingResponseDTO;
import com.epam.edp.demo.dto.feedback.FeedbackRequestDTO;
import com.epam.edp.demo.dto.feedback.FeedbackResponseDTO;
import com.epam.edp.demo.service.BookingService;
import com.epam.edp.demo.service.FeedbackService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/bookings")
@Tag(name = "Bookings", description = "Endpoints related to tour bookings.")
public class BookingController {

    private final BookingService bookingService;
    private final FeedbackService feedbackService;

    @Autowired
    public BookingController(BookingService bookingService, FeedbackService feedbackService) {
        this.bookingService = bookingService;
        this.feedbackService = feedbackService;
    }

    @Operation(summary = "Create a new tour booking (User Story 6)", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping
    public ResponseEntity<CreateBookingResponseDetailsDTO> createBooking(
            @Valid @RequestBody CreateBookingRequestDetailsDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(request));
    }

    @Operation(summary = "Get a specific booking by ID", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/{id}")
    public ResponseEntity<BookingDetailResponseDTO> getBookingById(@PathVariable String id, Principal principal) {
        return ResponseEntity.ok(bookingService.getBookingById(id, principal.getName()));
    }

    @Operation(summary = "Update a booking", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/{id}")
    public ResponseEntity<UpdateBookingResponseDTO> updateBooking(
            @PathVariable String id,
            @Valid @RequestBody UpdateBookingRequestDTO request,
            Principal principal) {
        return ResponseEntity.ok(bookingService.updateBooking(id, principal.getName(), request));
    }

    @Operation(summary = "Cancel a booking", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/{id}/cancel")
    public ResponseEntity<CancelBookingResponseDTO> cancelBooking(
            @PathVariable String id,
            @RequestBody(required = false) CancelBookingRequestDTO request,
            Principal principal) {
        return ResponseEntity.ok(bookingService.cancelBooking(id, principal.getName(), request));
    }

    @Operation(summary = "Submit in-app change request (Travel Agent)", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/{id}/change-requests")
    public ResponseEntity<ChangeRequestResponseDTO> createChangeRequest(
            @PathVariable String id,
            @Valid @RequestBody CreateChangeRequestDTO request,
            Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.createChangeRequest(id, principal.getName(), request));
    }

    @Operation(summary = "Approve change request (Customer)", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/{id}/change-requests/approve")
    public ResponseEntity<ChangeRequestResponseDTO> approveChangeRequest(
            @PathVariable String id,
            Principal principal) {
        return ResponseEntity.ok(
                bookingService.approveChangeRequest(id, principal.getName()));
    }

    @Operation(summary = "Reject change request (Customer)", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/{id}/change-requests/reject")
    public ResponseEntity<ChangeRequestResponseDTO> rejectChangeRequest(
            @PathVariable String id,
            Principal principal) {
        return ResponseEntity.ok(
                bookingService.rejectChangeRequest(id, principal.getName()));
    }

    @Operation(summary = "Confirm booking after document review (Travel Agent)", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/{id}/confirm")
    public ResponseEntity<ConfirmBookingResponseDTO> confirmBooking(
            @PathVariable String id,
            Principal principal) {
        return ResponseEntity.ok(bookingService.confirmBooking(id, principal.getName()));
    }

    /**
     * Upload documents (PDF / JPEG, max 200 KB each) to a booking via multipart/form-data.
     * Files are validated on the server, uploaded to AWS S3, and the S3 keys are stored
     * in the booking's documentUrls list (replacing any previous set).
     *
     * Field name: "files" (one or more)
     */
    @Operation(
        summary = "Upload booking documents to AWS S3 (PDF/JPEG ≤ 200 KB)",
        security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping(value = "/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentUploadResponseDTO> uploadDocuments(
            @PathVariable String id,
            @RequestParam("files") List<MultipartFile> files,
            Principal principal) {
        return ResponseEntity.ok(
                bookingService.uploadMultipartDocuments(id, principal.getName(), files));
    }

    /**
     * Retrieve the list of S3 document keys stored for a booking.
     */
    @Operation(
        summary = "Get document keys for a booking",
        security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/{id}/documents")
    public ResponseEntity<List<String>> getDocuments(
            @PathVariable String id, Principal principal) {
        return ResponseEntity.ok(bookingService.getDocumentUrls(id, principal.getName()));
    }

    /**
     * Returns pre-signed 1-hour view URLs for all documents of a booking.
     * Customers use this to view/download their uploaded passport and payment files.
     */
    @Operation(
        summary = "Get pre-signed view URLs for booking documents",
        security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/{id}/documents/view")
    public ResponseEntity<List<DocumentViewDTO>> getDocumentViewUrls(
            @PathVariable String id, Principal principal) {
        return ResponseEntity.ok(
                bookingService.getPresignedDocumentUrls(id, principal.getName()));
    }

    /**
     * Delete all documents from a booking (clears documentUrls and resets documentCount to 0).
     */
    @Operation(
        summary = "Delete all documents from a booking",
        security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/{id}/documents")
    public ResponseEntity<DocumentUploadResponseDTO> deleteDocuments(
            @PathVariable String id, Principal principal) {
        return ResponseEntity.ok(bookingService.deleteAllDocuments(id, principal.getName()));
    }

    @Operation(
        summary = "Delete a single document by S3 key from a booking",
        security = @SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/{id}/documents/single")
    public ResponseEntity<DocumentUploadResponseDTO> deleteSingleDocument(
            @PathVariable String id,
            @RequestParam String key,
            Principal principal) {
        return ResponseEntity.ok(
                bookingService.deleteSingleDocument(id, principal.getName(), key));
    }

    @Operation(summary = "Submit feedback for a booking", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/{id}/feedback")
    public ResponseEntity<FeedbackResponseDTO> submitFeedback(
            @PathVariable String id,
            @Valid @RequestBody FeedbackRequestDTO request,
            Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.submitFeedback(id, principal.getName(), request));
    }

    @Operation(summary = "Update feedback for a booking", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/{id}/feedback")
    public ResponseEntity<FeedbackResponseDTO> updateFeedback(
            @PathVariable String id,
            @Valid @RequestBody FeedbackRequestDTO request,
            Principal principal) {
        return ResponseEntity.ok(feedbackService.updateFeedback(id, principal.getName(), request));
    }

    @Operation(summary = "Get feedback for a booking", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/{id}/feedback")
    public ResponseEntity<FeedbackResponseDTO> getFeedback(
            @PathVariable String id,
            Principal principal) {
        return ResponseEntity.ok(feedbackService.getFeedback(id, principal.getName()));
    }

    @Operation(summary = "Get bookings for a specific user (User Story 6, User Story 2)", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping
    public ResponseEntity<BookedTourListResponseDTO> getBookings(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false, defaultValue = "false") boolean assignedToMe,
            Principal principal) {
        return ResponseEntity.ok(resolveBookings(userId, assignedToMe, principal));
    }

    private BookedTourListResponseDTO resolveBookings(String userId, boolean assignedToMe, Principal principal) {
        if (assignedToMe) {
            return bookingService.getBookingsByAgent(principal.getName());
        }
        return bookingService.getBookingsByUser(userId);
    }
}
