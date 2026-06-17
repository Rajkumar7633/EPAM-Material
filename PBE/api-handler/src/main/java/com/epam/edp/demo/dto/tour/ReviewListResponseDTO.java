package com.epam.edp.demo.dto.tour;

import com.epam.edp.demo.dto.PagedResponse;
import java.util.ArrayList;
import java.util.List;

public class ReviewListResponseDTO extends PagedResponse {
    private List<ReviewDTO> reviews;

    public ReviewListResponseDTO(List<ReviewDTO> reviews, int page, int pageSize, int totalPages, int totalItems) {
        super(page, pageSize, totalPages, totalItems);
        this.reviews = reviews == null ? null : new ArrayList<>(reviews);
    }

    public List<ReviewDTO> getReviews() { return reviews == null ? null : new ArrayList<>(reviews); }
    public void setReviews(List<ReviewDTO> reviews) { this.reviews = reviews == null ? null : new ArrayList<>(reviews); }
}
