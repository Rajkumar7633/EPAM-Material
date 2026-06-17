package com.epam.edp.demo.mapper;

import com.epam.edp.demo.dto.tour.GuestQuantityDTO;
import com.epam.edp.demo.dto.tour.TourDetailsDTO;
import com.epam.edp.demo.dto.tour.TourSummaryDTO;
import com.epam.edp.demo.entity.TourEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
public class TourMapper {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    public TourSummaryDTO toSummary(TourEntity t) {
        TourSummaryDTO dto = new TourSummaryDTO();
        dto.setId(t.getId());
        dto.setName(t.getName());
        dto.setDestination(t.getDestination());
        dto.setStartDate(t.getStartDates().isEmpty() ? null : t.getStartDates().get(0));
        dto.setDurations(t.getDurations());
        dto.setMealPlans(t.getMealPlans());
        dto.setPrice(formatMinPrice(t));
        dto.setRating(t.getRating());
        dto.setReviews(t.getReviewCount());
        dto.setFreeCancelation(t.getStartDates().isEmpty() ? null
                : computeFreeCancelation(t.getStartDates().get(0), t.getFreeCancelationDaysBefore()));
        dto.setImageUrl(t.getImageUrls() == null || t.getImageUrls().isEmpty() ? null : t.getImageUrls().get(0));
        return dto;
    }

    public TourDetailsDTO toDetails(TourEntity t) {
        TourDetailsDTO dto = new TourDetailsDTO();
        dto.setId(t.getId());
        dto.setName(t.getName());
        dto.setDestination(t.getDestination());
        dto.setRating(t.getRating());
        dto.setImageUrls(t.getImageUrls());
        dto.setSummary(t.getSummary());
        dto.setFreeCancelationDaysBefore(t.getFreeCancelationDaysBefore());
        dto.setDurations(t.getDurations());
        dto.setAccomodiation(t.getAccommodation());
        dto.setHotelName(t.getHotelName());
        dto.setHotelDescription(t.getHotelDescription());
        dto.setMealPlans(t.getMealPlans());
        dto.setCustomDetails(t.getCustomDetails());
        dto.setStartDates(t.getStartDates());
        dto.setGuestQuantity(new GuestQuantityDTO(t.getAdultsMaxValue(), t.getChildrenMaxValue(), t.getTotalMaxValue()));
        dto.setPrice(t.getPrice());
        dto.setMealSupplementsPerDay(t.getMealSupplementsPerDay());
        return dto;
    }

    private String formatMinPrice(TourEntity t) {
        int min = t.getPrice().values().stream()
                .mapToInt(this::parseDollarAmount)
                .min()
                .orElse(0);
        return "from $" + min + " for 1 person";
    }

    public int parseDollarAmount(String priceStr) {
        try {
            return Integer.parseInt(priceStr.replace("$", "").replace(",", "").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String computeFreeCancelation(String startDate, int daysBefore) {
        try {
            return LocalDate.parse(startDate, ISO).minusDays(daysBefore).format(ISO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
