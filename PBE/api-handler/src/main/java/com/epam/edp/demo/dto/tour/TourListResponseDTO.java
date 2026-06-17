package com.epam.edp.demo.dto.tour;

import com.epam.edp.demo.dto.PagedResponse;
import java.util.ArrayList;
import java.util.List;

public class TourListResponseDTO extends PagedResponse {
    private List<TourSummaryDTO> tours;

    public TourListResponseDTO(List<TourSummaryDTO> tours, int page, int pageSize, int totalPages, int totalItems) {
        super(page, pageSize, totalPages, totalItems);
        this.tours = tours == null ? null : new ArrayList<>(tours);
    }

    public List<TourSummaryDTO> getTours() { return tours == null ? null : new ArrayList<>(tours); }
    public void setTours(List<TourSummaryDTO> tours) { this.tours = tours == null ? null : new ArrayList<>(tours); }
}
