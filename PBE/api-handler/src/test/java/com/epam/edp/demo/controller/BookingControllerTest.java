package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.booking.*;
import com.epam.edp.demo.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import com.epam.edp.demo.testsupport.MockMvcTestSupport;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import org.springframework.mock.web.MockMultipartFile;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BookingControllerTest {

    @Mock private BookingService bookingService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcTestSupport
                .standaloneSetup(new BookingController(bookingService, null))
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    private UsernamePasswordAuthenticationToken principal(String name) {
        return new UsernamePasswordAuthenticationToken(name, null);
    }

    // ── createBooking ─────────────────────────────────────────────────────────

    @Test
    void createBooking_returns201() throws Exception {
        CreateBookingResponseDetailsDTO response = new CreateBookingResponseDetailsDTO("2099-12-20", "Booking confirmed");
        when(bookingService.createBooking(any())).thenReturn(response);

        String body = """
                {"userId":"u1","tourId":"t1","date":"2099-12-27","duration":"7 days",
                 "mealPlan":"BB","guests":{"adult":2,"children":0},"personalDetails":[]}
                """;

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.details").value("Booking confirmed"));
    }

    // ── getBookingById ────────────────────────────────────────────────────────

    @Test
    void getBookingById_returns200() throws Exception {
        BookingDetailResponseDTO detail = new BookingDetailResponseDTO(
                "b1", "t1", "BOOKED", null, "Paris", "Paris, FR", null, null, null, null, null, null, null, null, null, null);
        when(bookingService.getBookingById(eq("b1"), eq("user1"))).thenReturn(detail);

        mockMvc.perform(get("/bookings/b1")
                        .principal(principal("user1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("b1"))
                .andExpect(jsonPath("$.state").value("BOOKED"));
    }

    // ── updateBooking ─────────────────────────────────────────────────────────

    @Test
    void updateBooking_returns200() throws Exception {
        BookingDetailResponseDTO detail = new BookingDetailResponseDTO(
                "b1", "t1", "BOOKED", null, "Paris", null, null, null, null, null, null, null, null, null, null, null);
        UpdateBookingResponseDTO response = new UpdateBookingResponseDTO("Booking updated successfully", detail);
        when(bookingService.updateBooking(eq("b1"), eq("user1"), any())).thenReturn(response);

        String body = """
                {"date":"2099-07-01","duration":"7 days","mealPlan":"HB","guests":null,"personalDetails":null}
                """;

        mockMvc.perform(put("/bookings/b1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .principal(principal("user1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Booking updated successfully"));
    }

    // ── cancelBooking ─────────────────────────────────────────────────────────

    @Test
    void cancelBooking_returns200() throws Exception {
        CancelBookingResponseDTO response = new CancelBookingResponseDTO("Booking canceled successfully. No cancellation fee applied.", false);
        when(bookingService.cancelBooking(eq("b1"), eq("user1"), any())).thenReturn(response);

        mockMvc.perform(post("/bookings/b1/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
                        .principal(principal("user1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feeApplied").value(false));
    }

    @Test
    void cancelBooking_noBody_returns200() throws Exception {
        CancelBookingResponseDTO response = new CancelBookingResponseDTO("Booking canceled successfully. No cancellation fee applied.", false);
        when(bookingService.cancelBooking(eq("b1"), eq("user1"), isNull())).thenReturn(response);

        mockMvc.perform(post("/bookings/b1/cancel")
                        .principal(principal("user1")))
                .andExpect(status().isOk());
    }

    @Test
    void confirmBooking_returns200() throws Exception {
        BookingDetailResponseDTO detail = new BookingDetailResponseDTO(
                "b1", "t1", "CONFIRMED", null, "Paris", null, null, null, null, null, null, null, null, null, null, null);
        ConfirmBookingResponseDTO response =
                new ConfirmBookingResponseDTO("Booking confirmed successfully", detail);
        when(bookingService.confirmBooking(eq("b1"), eq("agent1"))).thenReturn(response);

        mockMvc.perform(post("/bookings/b1/confirm")
                        .principal(principal("agent1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Booking confirmed successfully"));
    }

    // ── uploadDocuments ───────────────────────────────────────────────────────

    @Test
    void uploadDocuments_returns200() throws Exception {
        DocumentUploadResponseDTO response = new DocumentUploadResponseDTO("Documents uploaded successfully", 2, List.of("key1", "key2"));
        when(bookingService.uploadMultipartDocuments(eq("b1"), eq("user1"), any())).thenReturn(response);

        MockMultipartFile file1 = new MockMultipartFile("files", "passport.pdf", "application/pdf", "pdf-content".getBytes());
        MockMultipartFile file2 = new MockMultipartFile("files", "payment.jpg", "image/jpeg", "jpg-content".getBytes());

        mockMvc.perform(multipart("/bookings/b1/documents")
                        .file(file1)
                        .file(file2)
                        .principal(principal("user1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDocuments").value(2));
    }

    // ── getBookings ───────────────────────────────────────────────────────────

    @Test
    void getBookings_byUserId_returns200() throws Exception {
        BookedTourListResponseDTO response = new BookedTourListResponseDTO(List.of());
        when(bookingService.getBookingsByUser("user1")).thenReturn(response);

        mockMvc.perform(get("/bookings")
                        .param("userId", "user1")
                        .principal(principal("user1")))
                .andExpect(status().isOk());
    }

    @Test
    void getBookings_assignedToMe_returns200() throws Exception {
        BookedTourListResponseDTO response = new BookedTourListResponseDTO(List.of());
        when(bookingService.getBookingsByAgent("agent1")).thenReturn(response);

        mockMvc.perform(get("/bookings")
                        .param("assignedToMe", "true")
                        .principal(principal("agent1")))
                .andExpect(status().isOk());
    }
}
