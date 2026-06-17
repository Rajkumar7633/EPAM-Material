package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.dto.tour.DestinationListResponseDTO;
import com.epam.edp.demo.dto.tour.TourDetailsDTO;
import com.epam.edp.demo.dto.tour.TourListResponseDTO;
import com.epam.edp.demo.dto.tour.TourSummaryDTO;
import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.mapper.TourMapper;
import com.epam.edp.demo.repository.TourRepository;
import com.epam.edp.demo.security.InjectionGuard;
import com.epam.edp.demo.service.TourService;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TourServiceImpl implements TourService {

    private static final Set<String> VALID_MEAL_PLANS = Set.of("BB", "HB", "FB", "AI");

    private static final Set<String> VALID_TOUR_TYPES = Set.of("RESORT", "HIKE", "CRUISE");

    private static final Set<String> VALID_SORT_VALUES = Set.of(
            "RATING_DESC", "RATING_ASC", "PRICE_DESC", "PRICE_ASC");

    private final TourRepository tourRepository;
    private final TourMapper tourMapper;

    public TourServiceImpl(TourRepository tourRepository, TourMapper tourMapper) {
        this.tourRepository = tourRepository;
        this.tourMapper = tourMapper;
    }

    @Override
    public DestinationListResponseDTO getDestinations(String query) {
        if (query == null || query.length() < 3) {
            throw new IllegalArgumentException("Destination query must be at least 3 characters");
        }
        InjectionGuard.assertSafe(query, "destination");
        String lower = query.toLowerCase();
        List<String> matches = tourRepository.findAll().stream()
                .map(TourEntity::getDestination)
                .distinct()
                .filter(d -> d.toLowerCase().contains(lower))
                .sorted()
                .collect(Collectors.toList());
        return new DestinationListResponseDTO(matches);
    }

    @Override
    public TourListResponseDTO getAvailableTours(int page, int pageSize, String destination,
                                                  String startDate, String duration,
                                                  int adults, int children,
                                                  String mealPlan, String tourType, String sortBy) {
        InjectionGuard.assertSafe(destination, "destination");
        InjectionGuard.assertSafe(startDate, "startDate");
        InjectionGuard.assertSafe(duration, "duration");
        InjectionGuard.assertSafe(mealPlan, "mealPlan");
        InjectionGuard.assertSafe(tourType, "tourType");
        InjectionGuard.assertSafe(sortBy, "sortBy");
        validateQueryParams(mealPlan, tourType, sortBy, page, pageSize);
        List<TourEntity> filtered = tourRepository.findAll().stream()
                .filter(t -> filterByDestination(t, destination))
                .filter(t -> filterByStartDate(t, startDate))
                .filter(t -> filterByDuration(t, duration))
                .filter(t -> filterByGuests(t, adults, children))
                .filter(t -> filterByMealPlan(t, mealPlan))
                .filter(t -> filterByTourType(t, tourType))
                .collect(Collectors.toList());

        filtered = sort(filtered, sortBy);

        int total = filtered.size();
        int totalPages = total == 0 ? 1 : (int) Math.ceil((double) total / pageSize);
        int from = Math.min((page - 1) * pageSize, total);
        int to = Math.min(from + pageSize, total);

        List<TourSummaryDTO> paginated = filtered.subList(from, to).stream()
                .map(tourMapper::toSummary)
                .collect(Collectors.toList());

        return new TourListResponseDTO(paginated, page, pageSize, totalPages, total);
    }

    @Override
    public TourDetailsDTO getTourById(String id) {
        return tourRepository.findById(id)
                .map(tourMapper::toDetails)
                .orElseThrow(() -> new ResourceNotFoundException("Tour not found: " + id));
    }

    private void validateQueryParams(String mealPlan, String tourType, String sortBy, int page, int pageSize) {
        if (mealPlan != null && !mealPlan.isBlank() && !VALID_MEAL_PLANS.contains(mealPlan.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Invalid mealPlan '" + mealPlan + "'. Allowed values: " + VALID_MEAL_PLANS);
        }
        if (tourType != null && !tourType.isBlank() && !VALID_TOUR_TYPES.contains(tourType.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Invalid tourType '" + tourType + "'. Allowed values: " + VALID_TOUR_TYPES);
        }
        if (sortBy != null && !sortBy.isBlank() && !VALID_SORT_VALUES.contains(sortBy.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Invalid sortBy '" + sortBy + "'. Allowed values: " + VALID_SORT_VALUES);
        }
        if (page < 1) {
            throw new IllegalArgumentException("Page number must be 1 or greater, got: " + page);
        }
        if (pageSize < 1) {
            throw new IllegalArgumentException("Page size must be 1 or greater, got: " + pageSize);
        }
    }

    private boolean filterByDestination(TourEntity t, String destination) {
        if (destination == null || destination.isBlank() || "Any destination".equalsIgnoreCase(destination)) {
            return true;
        }
        return t.getDestination().toLowerCase().contains(destination.toLowerCase());
    }

    private boolean filterByStartDate(TourEntity t, String startDate) {
        if (startDate == null || startDate.isBlank()) return true;
        return t.getStartDates().stream().anyMatch(d -> d.compareTo(startDate) >= 0);
    }

    private boolean filterByDuration(TourEntity t, String duration) {
        if (duration == null || duration.isBlank()) return true;
        return t.getDurations().contains(duration);
    }

    private boolean filterByGuests(TourEntity t, int adults, int children) {
        return adults <= t.getAdultsMaxValue()
                && children <= t.getChildrenMaxValue()
                && (adults + children) <= t.getTotalMaxValue();
    }

    private boolean filterByMealPlan(TourEntity t, String mealPlan) {
        if (mealPlan == null || mealPlan.isBlank()) return true;
        String code = "(" + mealPlan.toUpperCase() + ")";
        return t.getMealPlans().stream().anyMatch(mp -> mp.contains(code));
    }

    private boolean filterByTourType(TourEntity t, String tourType) {
        if (tourType == null || tourType.isBlank()) return true;
        return t.getTourType().equalsIgnoreCase(tourType);
    }

    private List<TourEntity> sort(List<TourEntity> list, String sortBy) {
        if (sortBy == null) {
            sortBy = "RATING_DESC";
        }
        return switch (sortBy) {
            case "RATING_ASC"  -> list.stream().sorted(Comparator.comparingDouble(TourEntity::getRating)).collect(Collectors.toList());
            case "PRICE_DESC"  -> list.stream().sorted(Comparator.comparingInt(this::minPrice).reversed()).collect(Collectors.toList());
            case "PRICE_ASC"   -> list.stream().sorted(Comparator.comparingInt(this::minPrice)).collect(Collectors.toList());
            default            -> list.stream().sorted(Comparator.comparingDouble(TourEntity::getRating).reversed()).collect(Collectors.toList());
        };
    }

    private int minPrice(TourEntity t) {
        return t.getPrice().values().stream()
                .mapToInt(tourMapper::parseDollarAmount)
                .min()
                .orElse(0);
    }
}
