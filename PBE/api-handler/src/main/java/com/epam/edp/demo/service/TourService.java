package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.tour.DestinationListResponseDTO;
import com.epam.edp.demo.dto.tour.TourDetailsDTO;
import com.epam.edp.demo.dto.tour.TourListResponseDTO;

public interface TourService {
    DestinationListResponseDTO getDestinations(String query);
    TourListResponseDTO getAvailableTours(int page, int pageSize, String destination,
                                          String startDate, String duration,
                                          int adults, int children,
                                          String mealPlan, String tourType, String sortBy);
    TourDetailsDTO getTourById(String id);
}
