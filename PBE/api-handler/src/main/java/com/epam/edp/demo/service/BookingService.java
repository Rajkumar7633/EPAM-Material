package com.epam.edp.demo.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.epam.edp.demo.dto.booking.BookedTourListResponseDTO;
import com.epam.edp.demo.dto.booking.BookingDetailResponseDTO;
import com.epam.edp.demo.dto.booking.CancelBookingRequestDTO;
import com.epam.edp.demo.dto.booking.CancelBookingResponseDTO;
import com.epam.edp.demo.dto.booking.ConfirmBookingResponseDTO;
import com.epam.edp.demo.dto.booking.CreateBookingRequestDetailsDTO;
import com.epam.edp.demo.dto.booking.CreateBookingResponseDetailsDTO;
import com.epam.edp.demo.dto.booking.DocumentUploadResponseDTO;
import com.epam.edp.demo.dto.booking.DocumentViewDTO;
import com.epam.edp.demo.dto.booking.ChangeRequestResponseDTO;
import com.epam.edp.demo.dto.booking.CreateChangeRequestDTO;
import com.epam.edp.demo.dto.booking.UpdateBookingRequestDTO;
import com.epam.edp.demo.dto.booking.UpdateBookingResponseDTO;

public interface BookingService {
    CreateBookingResponseDetailsDTO createBooking(CreateBookingRequestDetailsDTO request);
    BookedTourListResponseDTO getBookingsByUser(String userId);
    BookingDetailResponseDTO getBookingById(String bookingId, String currentUserId);
    CancelBookingResponseDTO cancelBooking(String bookingId, String currentUserId, CancelBookingRequestDTO request);
    UpdateBookingResponseDTO updateBooking(String bookingId, String currentUserId, UpdateBookingRequestDTO request);

    /** Legacy: store plain URLs (kept for test/internal use). */
    DocumentUploadResponseDTO uploadDocuments(String bookingId, String currentUserId, List<String> documentUrls);

    /** Multipart: validate files, upload to S3, replace booking's documentUrls. */
    DocumentUploadResponseDTO uploadMultipartDocuments(String bookingId, String currentUserId, List<MultipartFile> files);

    /** Return current document URLs for a booking. */
    List<String> getDocumentUrls(String bookingId, String currentUserId);

    /** Return pre-signed view URLs for all documents of a booking. */
    List<DocumentViewDTO> getPresignedDocumentUrls(String bookingId, String currentUserId);

    /** Delete all documents from a booking (also removes objects from S3). */
    DocumentUploadResponseDTO deleteAllDocuments(String bookingId, String currentUserId);

    /** Delete a single document by its S3 key from a booking. */
    DocumentUploadResponseDTO deleteSingleDocument(String bookingId, String currentUserId, String key);

    BookedTourListResponseDTO getBookingsByAgent(String agentId);
    ConfirmBookingResponseDTO confirmBooking(String bookingId, String agentId);
    ChangeRequestResponseDTO createChangeRequest(
            String bookingId, String agentId, CreateChangeRequestDTO request);
    ChangeRequestResponseDTO approveChangeRequest(String bookingId, String customerId);
    ChangeRequestResponseDTO rejectChangeRequest(String bookingId, String customerId);
}
