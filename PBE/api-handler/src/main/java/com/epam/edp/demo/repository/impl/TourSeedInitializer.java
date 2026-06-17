package com.epam.edp.demo.repository.impl;

import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.repository.TourRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class TourSeedInitializer {

    private static final Logger log = LoggerFactory.getLogger(TourSeedInitializer.class);

    private final TourRepository tourRepository;

    public TourSeedInitializer(TourRepository tourRepository) {
        this.tourRepository = tourRepository;
    }

    // ID of the first main tour — used to detect whether the main tours are already seeded
    private static final String GARDEN_RESORT_ID = "123e4567-e89b-12d3-a456-426614174001";

    @EventListener(ApplicationReadyEvent.class)
    public void seedIfEmpty() {
        // Check for a specific known tour rather than count() > 0,
        // because TestDataSeedRunner may have already inserted the test tour.
        if (tourRepository.findById(GARDEN_RESORT_ID).isPresent()) {
            log.info("Main tours already seeded; skipping.");
            return;
        }
        List<TourEntity> seeds = List.of(
                gardenResort(),
                dolomitesHike(),
                tropicalCaribe(),
                caribbeanCruise(),
                barahonaBeach(),
                alpsHike(),
                mediterraneanCruise()
        );
        tourRepository.saveAll(seeds);
        log.info("Seeded tours collection with {} document(s).", seeds.size());
    }

    private static TourEntity buildTour(String id, String name, String destination, String tourType,
            double rating, int reviewCount, List<String> startDates, List<String> durations,
            List<String> mealPlans, Map<String, String> price, int freeCancelDays,
            List<String> imageUrls, String summary, String accommodation, String hotelName,
            String hotelDescription, Map<String, String> customDetails,
            int adultsMax, int childrenMax, int totalMax, Map<String, String> mealSupplements) {
        TourEntity t = new TourEntity();
        t.setId(id);
        t.setName(name);
        t.setDestination(destination);
        t.setTourType(tourType);
        t.setRating(rating);
        t.setReviewCount(reviewCount);
        t.setStartDates(startDates);
        t.setDurations(durations);
        t.setMealPlans(mealPlans);
        t.setPrice(price);
        t.setFreeCancelationDaysBefore(freeCancelDays);
        t.setImageUrls(imageUrls);
        t.setSummary(summary);
        t.setAccommodation(accommodation);
        t.setHotelName(hotelName);
        t.setHotelDescription(hotelDescription);
        t.setCustomDetails(customDetails);
        t.setAdultsMaxValue(adultsMax);
        t.setChildrenMaxValue(childrenMax);
        t.setTotalMaxValue(totalMax);
        t.setMealSupplementsPerDay(mealSupplements);
        return t;
    }

    private static TourEntity gardenResort() {
        return buildTour(
                "123e4567-e89b-12d3-a456-426614174001",
                "Garden Resort & Spa",
                "Punta Cana, Dominican Republic",
                "RESORT", 5.0, 19,
                List.of("2026-06-06", "2026-06-13", "2026-06-20"),
                List.of("7 days", "10 days", "12 days"),
                List.of("Breakfast (BB)", "Half-board (HB)", "Full-board (FB)", "All inclusive (AI)"),
                Map.of("7 days", "$1400", "10 days", "$1800", "12 days", "$2100"),
                10,
                List.of("/bookings/garden-resort-spa.png", "/bookings/tropical-caribe.png", "/bookings/costa-cruise.png", "/bookings/riverside-resort.png"),
                "Luxury resort experience in the heart of Punta Cana. Garden Resort & Spa offers stunning beaches, world-class spa services, and exceptional cuisine.",
                "You will stay in luxurious ocean-view rooms featuring modern amenities and private balconies overlooking the turquoise Caribbean Sea.",
                "Garden Resort & Spa",
                "A 5-star all-inclusive resort nestled in the tropical paradise of Punta Cana, Dominican Republic.",
                Map.of("Pool", "3 outdoor pools", "Beach", "Private beach access", "Spa", "Full-service spa & wellness center"),
                4, 2, 6,
                Map.of("BB", "$0", "HB", "$30", "FB", "$50", "AI", "$70"));
    }

    private static TourEntity dolomitesHike() {
        Map<String, String> details = new LinkedHashMap<>();
        details.put("Tourguide", "English, Italian");
        details.put("Transfer", "Organized transfer from Milan airport.");
        details.put("Small group", "Maximum number of participants: 8");
        return buildTour(
                "123e4567-e89b-12d3-a456-426614174002",
                "Dolomites: 7-day guided hike",
                "Dolomites Mountains, Italy",
                "HIKE", 4.73, 5,
                List.of("2026-07-05", "2026-07-12", "2026-07-19"),
                List.of("7 days", "10 days", "12 days"),
                List.of("Breakfast (BB)", "Half-board (HB)", "Full-board (FB)"),
                Map.of("7 days", "$1400", "10 days", "$1900", "12 days", "$2200"),
                10,
                List.of("/bookings/a-guided-hike-dolomites.png", "/bookings/jungle-villa.png", "/bookings/riverside-resort.png"),
                "Experience the excitement of 7 days among the wonders of the Brenta Dolomites! Unforgettable excursions, breathtaking views, 7 days of adventure in a paradise.",
                "During your hike in Dolomites, you will be accommodated in mountain huts. The tour package includes stays in shared dormitory-style rooms. Solo travelers will be placed with another traveler of the same gender, as indicated by the gender marker on their passports.",
                null, null,
                details,
                8, 0, 8,
                Map.of("BB", "$0", "HB", "$25", "FB", "$40"));
    }

    private static TourEntity tropicalCaribe() {
        return buildTour(
                "123e4567-e89b-12d3-a456-426614174003",
                "Tropical Caribe",
                "Punta Cana, Dominican Republic",
                "RESORT", 4.5, 23,
                List.of("2026-06-14", "2026-06-21", "2026-06-28"),
                List.of("7 days", "10 days", "12 days"),
                List.of("Breakfast (BB)", "Half-board (HB)", "All inclusive (AI)"),
                Map.of("7 days", "$1200", "10 days", "$1650", "12 days", "$1950"),
                7,
                List.of("/bookings/tropical-caribe.png", "/bookings/garden-resort-spa.png", "/bookings/riverside-resort.png", "/bookings/costa-cruise.png"),
                "Discover the vibrant colors and rhythms of Tropical Caribe. Enjoy pristine beaches and authentic Caribbean hospitality in Punta Cana.",
                "Stay at Tropical Caribe Hotel, a beachfront property with stunning ocean views and direct beach access.",
                "Tropical Caribe Hotel",
                "A vibrant beachfront hotel offering authentic Caribbean hospitality in Punta Cana.",
                Map.of("Beach", "Direct beach access", "Entertainment", "Live shows nightly"),
                4, 3, 6,
                Map.of("BB", "$0", "HB", "$25", "AI", "$60"));
    }

    private static TourEntity caribbeanCruise() {
        return buildTour(
                "123e4567-e89b-12d3-a456-426614174004",
                "Caribbean Cruise Adventure",
                "Caribbean Sea",
                "CRUISE", 4.8, 42,
                List.of("2026-08-01", "2026-08-15", "2026-09-01"),
                List.of("7 days", "10 days", "12 days"),
                List.of("Full-board (FB)", "All inclusive (AI)"),
                Map.of("7 days", "$1800", "10 days", "$2500", "12 days", "$2900"),
                14,
                List.of("/bookings/costa-cruise.png", "/bookings/tropical-caribe.png", "/bookings/garden-resort-spa.png"),
                "Set sail on the adventure of a lifetime through the stunning Caribbean islands. Visit pristine beaches, vibrant coral reefs, and charming port towns.",
                "Stay in comfortable en-suite cabins aboard our modern cruise ship with ocean views and all amenities included.",
                null, null,
                Map.of("Ports", "7 island stops", "Onboard", "Pool, spa, casino, multiple restaurants", "Shore excursions", "Optional excursions at each port"),
                2, 2, 4,
                Map.of("FB", "$0", "AI", "$45"));
    }

    private static TourEntity barahonaBeach() {
        return buildTour(
                "123e4567-e89b-12d3-a456-426614174005",
                "Barahona Beach Escape",
                "Barahona, Dominican Republic",
                "RESORT", 4.2, 11,
                List.of("2026-06-20", "2026-07-04", "2026-07-18"),
                List.of("7 days", "10 days", "12 days"),
                List.of("Breakfast (BB)", "Half-board (HB)"),
                Map.of("7 days", "$1100", "10 days", "$1500", "12 days", "$1750"),
                5,
                List.of("/bookings/riverside-resort.png", "/bookings/tropical-caribe.png", "/bookings/garden-resort-spa.png"),
                "Escape to the unspoiled beauty of Barahona, one of the Dominican Republic's best-kept secrets. Pristine beaches and lush mountains await.",
                "Stay at a charming boutique hotel in Barahona with ocean views and locally sourced cuisine.",
                "Barahona Beach Hotel",
                "An intimate boutique hotel celebrating the natural beauty and culture of the Barahona region.",
                Map.of("Beach", "Secluded private beach", "Activities", "Snorkeling, hiking, whale watching"),
                4, 2, 5,
                Map.of("BB", "$0", "HB", "$20"));
    }

    private static TourEntity alpsHike() {
        return buildTour(
                "123e4567-e89b-12d3-a456-426614174006",
                "Swiss Alps Hiking Adventure",
                "Swiss Alps, Switzerland",
                "HIKE", 4.9, 8,
                List.of("2026-07-20", "2026-08-03", "2026-08-17"),
                List.of("7 days", "10 days", "12 days"),
                List.of("Breakfast (BB)", "Half-board (HB)", "Full-board (FB)"),
                Map.of("7 days", "$1600", "10 days", "$2100", "12 days", "$2450"),
                10,
                List.of("/bookings/jungle-villa.png", "/bookings/a-guided-hike-dolomites.png", "/bookings/riverside-resort.png"),
                "Conquer the majestic Swiss Alps on a guided hiking adventure. Snow-capped peaks, crystal-clear mountain lakes, and charming alpine villages await.",
                "Stay in cozy alpine lodges and mountain chalets with warm hospitality and breathtaking views of the Swiss Alps.",
                null, null,
                Map.of("Guide", "Certified Swiss mountain guide", "Difficulty", "Moderate to challenging", "Group size", "Maximum 10 participants"),
                10, 0, 10,
                Map.of("BB", "$0", "HB", "$35", "FB", "$55"));
    }

    private static TourEntity mediterraneanCruise() {
        return buildTour(
                "123e4567-e89b-12d3-a456-426614174007",
                "Mediterranean Cruise",
                "Mediterranean Sea",
                "CRUISE", 4.6, 31,
                List.of("2026-09-05", "2026-09-19", "2026-10-03"),
                List.of("7 days", "10 days", "12 days"),
                List.of("Half-board (HB)", "Full-board (FB)", "All inclusive (AI)"),
                Map.of("7 days", "$2000", "10 days", "$2600", "12 days", "$3000"),
                14,
                List.of("/bookings/costa-cruise.png", "/bookings/garden-resort-spa.png", "/bookings/tropical-caribe.png", "/bookings/riverside-resort.png"),
                "Sail the legendary Mediterranean Sea and discover the ancient wonders, stunning coastlines, and rich cultures of Southern Europe.",
                "Luxurious ocean-view staterooms aboard our premium Mediterranean cruise liner with world-class dining and entertainment.",
                null, null,
                Map.of("Ports", "Barcelona, Rome, Athens, Dubrovnik", "Onboard", "Infinity pool, fine dining, spa", "Shore excursions", "Guided tours included at key ports"),
                2, 2, 4,
                Map.of("HB", "$0", "FB", "$30", "AI", "$60"));
    }
}
