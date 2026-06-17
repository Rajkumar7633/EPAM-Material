package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.tour.*;
import com.epam.edp.demo.service.ReviewService;
import com.epam.edp.demo.service.TourService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import com.epam.edp.demo.testsupport.MockMvcTestSupport;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TourControllerTest {

    @Mock private TourService tourService;
    @Mock private ReviewService reviewService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcTestSupport
                .standaloneSetup(new TourController(tourService, reviewService))
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    void getDestinations_returns200() throws Exception {
        DestinationListResponseDTO response = new DestinationListResponseDTO(List.of("Paris", "Rome"));
        when(tourService.getDestinations("Pa")).thenReturn(response);

        mockMvc.perform(get("/tours/destinations").param("destination", "Pa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destinations[0]").value("Paris"));
    }

    @Test
    void getAvailableTours_withDefaults_returns200() throws Exception {
        TourListResponseDTO response = new TourListResponseDTO(List.of(), 1, 6, 1, 0);
        when(tourService.getAvailableTours(anyInt(), anyInt(), anyString(), any(), any(),
                anyInt(), anyInt(), any(), any(), anyString())).thenReturn(response);

        mockMvc.perform(get("/tours/available"))
                .andExpect(status().isOk());
    }

    @Test
    void getAvailableTours_withAllParams_returns200() throws Exception {
        TourListResponseDTO response = new TourListResponseDTO(List.of(), 1, 6, 1, 0);
        when(tourService.getAvailableTours(anyInt(), anyInt(), anyString(), any(), any(),
                anyInt(), anyInt(), any(), any(), anyString())).thenReturn(response);

        mockMvc.perform(get("/tours/available")
                        .param("page", "2")
                        .param("pageSize", "10")
                        .param("destination", "Paris")
                        .param("startDate", "2099-06-01")
                        .param("duration", "7 days")
                        .param("adults", "2")
                        .param("children", "1")
                        .param("mealPlan", "BB")
                        .param("tourType", "BEACH")
                        .param("sortBy", "PRICE_ASC"))
                .andExpect(status().isOk());
    }

    @Test
    void getTourById_returns200() throws Exception {
        TourDetailsDTO detail = new TourDetailsDTO();
        detail.setId("t1");
        detail.setName("Paris Adventure");
        when(tourService.getTourById("t1")).thenReturn(detail);

        mockMvc.perform(get("/tours/t1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("t1"));
    }

    @Test
    void getReviews_withDefaults_returns200() throws Exception {
        ReviewListResponseDTO response = new ReviewListResponseDTO(List.of(), 1, 4, 1, 0);
        when(reviewService.getReviews(eq("t1"), anyInt(), anyInt(), anyString())).thenReturn(response);

        mockMvc.perform(get("/tours/t1/reviews"))
                .andExpect(status().isOk());
    }

    @Test
    void getReviews_withParams_returns200() throws Exception {
        ReviewListResponseDTO response = new ReviewListResponseDTO(List.of(), 2, 4, 1, 0);
        when(reviewService.getReviews("t1", 2, 4, "NEWEST")).thenReturn(response);

        mockMvc.perform(get("/tours/t1/reviews")
                        .param("page", "2")
                        .param("pageSize", "4")
                        .param("sortBy", "NEWEST"))
                .andExpect(status().isOk());
    }
}
