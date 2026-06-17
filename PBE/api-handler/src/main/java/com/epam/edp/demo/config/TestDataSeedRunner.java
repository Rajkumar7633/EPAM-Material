package com.epam.edp.demo.config;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.entity.ReviewEntity;
import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.repository.BookingRepository;
import com.epam.edp.demo.repository.ReviewRepository;
import com.epam.edp.demo.repository.TourRepository;
import com.epam.edp.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Seeds test users and a completed booking for testing the feedback moderation feature.
 * Creates:
 * - Regular user (john.doe@example.com)
 * - Admin user (admin@example.com)
 * - Travel agent (agent@travel-agency.com)
 * - 6 additional realistic reviewer users
 * - Completed tour with FINISHED booking for testing feedback
 * - Realistic reviews across existing tours
 */
@Component
@Order(10) // Run after other seeders
public class TestDataSeedRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(TestDataSeedRunner.class);

    private final UserRepository userRepository;
    private final TourRepository tourRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    // Fixed IDs for easier testing
    private static final String TEST_USER_ID = "test-user-001";
    private static final String TEST_TOUR_ID = "test-tour-finished-001";
    private static final String TEST_BOOKING_ID = "test-booking-finished-001";
    private static final String TEST_STARTED_TOUR_ID = "test-tour-started-001";
    private static final String TEST_STARTED_BOOKING_ID = "test-booking-started-001";

    // Existing tour IDs from TourSeedInitializer
    private static final String TOUR_GARDEN_RESORT   = "123e4567-e89b-12d3-a456-426614174001";
    private static final String TOUR_DOLOMITES       = "123e4567-e89b-12d3-a456-426614174002";
    private static final String TOUR_TROPICAL_CARIBE = "123e4567-e89b-12d3-a456-426614174003";
    private static final String TOUR_CARIBBEAN_CRUISE= "123e4567-e89b-12d3-a456-426614174004";
    private static final String TOUR_BARAHONA        = "123e4567-e89b-12d3-a456-426614174005";
    private static final String TOUR_ALPS            = "123e4567-e89b-12d3-a456-426614174006";
    private static final String TOUR_MEDITERRANEAN   = "123e4567-e89b-12d3-a456-426614174007";

    public TestDataSeedRunner(UserRepository userRepository,
                             TourRepository tourRepository,
                             BookingRepository bookingRepository,
                             ReviewRepository reviewRepository,
                             PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tourRepository = tourRepository;
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            seedTestUsers();
            seedCompletedTour();
            seedFinishedBooking();
            seedStartedTour();
            seedStartedBooking();
            seedReviewerUsers();
            seedRealisticReviews();
            log.info("✓ Test data seeding completed successfully");
        } catch (Exception e) {
            log.warn("Test data seeding failed: {}", e.getMessage());
        }
    }

    private void seedTestUsers() {
        // Seed regular user
        if (userRepository.findByEmailIgnoreCase("john.doe@example.com").isEmpty()) {
            User user = new User("john.doe@example.com", 
                                passwordEncoder.encode("Password123!"),
                                "John",
                                "Doe",
                                Role.CUSTOMER);
            user.setPhotoUrl("https://randomuser.me/api/portraits/men/11.jpg");
            userRepository.save(user);
            log.info("Seeded test user: john.doe@example.com (password: Password123!)");
        } else {
            userRepository.findByEmailIgnoreCase("john.doe@example.com").ifPresent(existing -> {
                if (existing.getPhotoUrl() == null) {
                    existing.setPhotoUrl("https://randomuser.me/api/portraits/men/11.jpg");
                    userRepository.save(existing);
                    log.info("Backfilled photoUrl for john.doe@example.com");
                }
            });
        }

        // Seed admin user
        if (userRepository.findByEmailIgnoreCase("admin@example.com").isEmpty()) {
            User admin = new User("admin@example.com",
                                 passwordEncoder.encode("Admin123!"),
                                 "Admin",
                                 "User",
                                 Role.ADMIN);
            userRepository.save(admin);
            log.info("Seeded admin user: admin@example.com (password: Admin123!)");
        }

        // Seed travel agent
        if (userRepository.findByEmailIgnoreCase("agent@travel-agency.com").isEmpty()) {
            User agent = new User("agent@travel-agency.com",
                                 passwordEncoder.encode("Agent123!"),
                                 "Travel",
                                 "Agent",
                                 Role.TRAVEL_AGENT);
            userRepository.save(agent);
            log.info("Seeded travel agent: agent@travel-agency.com (password: Agent123!)");
        }
    }

    private void seedCompletedTour() {
        if (tourRepository.findById(TEST_TOUR_ID).isPresent()) {
            return; // Already seeded
        }

        TourEntity tour = new TourEntity();
        tour.setId(TEST_TOUR_ID);
        tour.setName("Completed Paradise Beach Getaway");
        tour.setDestination("Cancun, Mexico");
        tour.setTourType("RESORT");
        tour.setRating(4.7);
        tour.setReviewCount(0);
        
        // Past dates to ensure it's completed
        tour.setStartDates(List.of("2026-05-01", "2026-05-15"));
        tour.setDurations(List.of("7 days", "10 days"));
        tour.setMealPlans(List.of("Breakfast (BB)", "Half-board (HB)", "All inclusive (AI)"));
        tour.setPrice(Map.of("7 days", "$1300", "10 days", "$1700"));
        tour.setFreeCancelationDaysBefore(7);
        
        tour.setImageUrls(List.of(
            "/bookings/tropical-caribe.png",
            "/bookings/garden-resort-spa.png",
            "/bookings/costa-cruise.png"
        ));
        
        tour.setSummary("A wonderful beach resort experience in Cancun. This tour has been completed and is perfect for testing feedback features.");
        tour.setAccommodation("Luxurious beachfront rooms with ocean views and modern amenities.");
        tour.setHotelName("Paradise Beach Resort");
        tour.setHotelDescription("A premium 5-star resort on the pristine beaches of Cancun.");
        
        tour.setCustomDetails(Map.of(
            "Beach", "Private beach access",
            "Pool", "2 infinity pools",
            "Spa", "Full-service spa"
        ));
        
        tour.setAdultsMaxValue(4);
        tour.setChildrenMaxValue(2);
        tour.setTotalMaxValue(6);
        tour.setMealSupplementsPerDay(Map.of("BB", "$0", "HB", "$25", "AI", "$65"));

        tourRepository.save(tour);
        log.info("Seeded completed tour: {} (ID: {})", tour.getName(), TEST_TOUR_ID);
    }

    private void seedFinishedBooking() {
        if (bookingRepository.findById(TEST_BOOKING_ID).isPresent()) {
            return; // Already seeded
        }

        // Get the actual user ID from database
        String userId = userRepository.findByEmailIgnoreCase("john.doe@example.com")
                .map(User::getId)
                .orElse(TEST_USER_ID);
        
        String agentId = userRepository.findByEmailIgnoreCase("agent@travel-agency.com")
                .map(User::getId)
                .orElse(null);

        BookingEntity booking = new BookingEntity();
        booking.setId(TEST_BOOKING_ID);
        booking.setUserId(userId);
        booking.setContactEmail("john.doe@example.com");
        booking.setTourId(TEST_TOUR_ID);
        booking.setTravelAgentId(agentId);
        booking.setState("FINISHED"); // Completed booking
        booking.setDate("2026-05-01");
        booking.setDuration("7 days");
        booking.setMealPlan("All inclusive (AI)");
        booking.setAdultCount(2);
        booking.setChildrenCount(0);
        
        // Personal details
        booking.setPersonalDetails(List.of(
            Map.of(
                "firstName", "John",
                "lastName", "Doe",
                "type", "adult",
                "passportNumber", "X1234567"
            ),
            Map.of(
                "firstName", "Jane",
                "lastName", "Doe",
                "type", "adult",
                "passportNumber", "X7654321"
            )
        ));
        
        booking.setDocumentCount(0);
        booking.setCreatedAt(nowUtc());

        bookingRepository.save(booking);
        log.info("Seeded finished booking: {} for user john.doe@example.com", TEST_BOOKING_ID);
        log.info("  → Use this booking to test feedback submission and AI moderation");
    }

    // ─── Reviewer users ───────────────────────────────────────────────────────

    private void seedStartedTour() {
        if (tourRepository.findById(TEST_STARTED_TOUR_ID).isPresent()) {
            return;
        }

        TourEntity tour = new TourEntity();
        tour.setId(TEST_STARTED_TOUR_ID);
        tour.setName("Mediterranean Island Hopper (In Progress)");
        tour.setDestination("Santorini, Greece");
        tour.setTourType("CRUISE");
        tour.setRating(4.8);
        tour.setReviewCount(0);

        // Current-ish dates so it's "in progress"
        tour.setStartDates(List.of("2026-05-20", "2026-06-01"));
        tour.setDurations(List.of("7 days", "10 days"));
        tour.setMealPlans(List.of("Half-board (HB)", "All inclusive (AI)"));
        tour.setPrice(Map.of("7 days", "$1500", "10 days", "$2000"));
        tour.setFreeCancelationDaysBefore(14);

        tour.setImageUrls(List.of(
            "/bookings/costa-cruise.png",
            "/bookings/tropical-caribe.png",
            "/bookings/garden-resort-spa.png"
        ));

        tour.setSummary("Island hopping through the stunning Greek archipelago. Currently ongoing — perfect for testing the 'Started' booking feedback flow.");
        tour.setAccommodation("Boutique cabins aboard a premium sailing vessel with sea views.");
        tour.setHotelName("Aegean Voyager");
        tour.setHotelDescription("A luxury sailing ship visiting the most iconic Greek islands.");

        tour.setCustomDetails(Map.of(
            "Islands", "Santorini, Mykonos, Crete, Rhodes",
            "Activities", "Snorkeling, island excursions, sunset cruises"
        ));

        tour.setAdultsMaxValue(4);
        tour.setChildrenMaxValue(2);
        tour.setTotalMaxValue(6);
        tour.setMealSupplementsPerDay(Map.of("HB", "$30", "AI", "$70"));

        tourRepository.save(tour);
        log.info("Seeded started tour: {} (ID: {})", tour.getName(), TEST_STARTED_TOUR_ID);
    }

    private void seedStartedBooking() {
        if (bookingRepository.findById(TEST_STARTED_BOOKING_ID).isPresent()) {
            return;
        }

        String userId = userRepository.findByEmailIgnoreCase("john.doe@example.com")
                .map(User::getId)
                .orElse(TEST_USER_ID);

        String agentId = userRepository.findByEmailIgnoreCase("agent@travel-agency.com")
                .map(User::getId)
                .orElse(null);

        BookingEntity booking = new BookingEntity();
        booking.setId(TEST_STARTED_BOOKING_ID);
        booking.setUserId(userId);
        booking.setContactEmail("john.doe@example.com");
        booking.setTourId(TEST_STARTED_TOUR_ID);
        booking.setTravelAgentId(agentId);
        booking.setState("STARTED"); // In-progress booking
        booking.setDate("2026-05-20");
        booking.setDuration("7 days");
        booking.setMealPlan("All inclusive (AI)");
        booking.setAdultCount(1);
        booking.setChildrenCount(0);

        booking.setPersonalDetails(List.of(
            Map.of(
                "firstName", "John",
                "lastName", "Doe",
                "type", "adult",
                "passportNumber", "X1234567"
            )
        ));

        booking.setDocumentCount(0);
        booking.setCreatedAt(nowUtc());

        bookingRepository.save(booking);
        log.info("Seeded started booking: {} for user john.doe@example.com", TEST_STARTED_BOOKING_ID);
        log.info("  → Use this booking to test feedback on an in-progress tour");
    }



    private static final List<String[]> REVIEWER_PROFILES = List.of(
        new String[]{"sarah.mitchell@gmail.com",  "Sarah",   "Mitchell",  "https://randomuser.me/api/portraits/women/44.jpg"},
        new String[]{"carlos.ramos@outlook.com",  "Carlos",  "Ramos",     "https://randomuser.me/api/portraits/men/32.jpg"},
        new String[]{"emma.watson@yahoo.com",      "Emma",    "Watson",    "https://randomuser.me/api/portraits/women/68.jpg"},
        new String[]{"liam.nguyen@gmail.com",      "Liam",    "Nguyen",    "https://randomuser.me/api/portraits/men/75.jpg"},
        new String[]{"priya.sharma@gmail.com",     "Priya",   "Sharma",    "https://randomuser.me/api/portraits/women/21.jpg"},
        new String[]{"michael.chen@hotmail.com",   "Michael", "Chen",      "https://randomuser.me/api/portraits/men/54.jpg"}
    );

    private void seedReviewerUsers() {
        for (String[] profile : REVIEWER_PROFILES) {
            String email = profile[0];
            if (userRepository.findByEmailIgnoreCase(email).isEmpty()) {
                User user = new User(email,
                        passwordEncoder.encode("Reviewer123!"),
                        profile[1],
                        profile[2],
                        Role.CUSTOMER);
                user.setPhotoUrl(profile[3]); // set avatar so live resolution works
                userRepository.save(user);
                log.info("Seeded reviewer user: {} {}", profile[1], profile[2]);
            } else {
                // Backfill photoUrl for existing seeded users that were saved without it
                userRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
                    if (existing.getPhotoUrl() == null) {
                        existing.setPhotoUrl(profile[3]);
                        userRepository.save(existing);
                        log.info("Backfilled photoUrl for reviewer: {} {}", profile[1], profile[2]);
                    }
                });
            }
        }
    }

    // ─── Realistic reviews ────────────────────────────────────────────────────

    private static final List<Object[]> REVIEW_DATA = List.of(
        new Object[]{"rev-b-001", TOUR_GARDEN_RESORT,    "sarah.mitchell@gmail.com",  5, "Absolutely stunning resort! The beach was pristine and the staff went above and beyond. The infinity pool at sunset is something I'll never forget. Would 100% book again.", "2026-04-15T08:23:11Z"},
        new Object[]{"rev-b-002", TOUR_GARDEN_RESORT,    "carlos.ramos@outlook.com",  4, "Great resort overall. The food was excellent and the rooms were spacious. Only minor issue was the Wi-Fi being a bit spotty in some areas, but honestly I was there to relax so it didn't matter much.", "2026-04-22T14:10:45Z"},
        new Object[]{"rev-b-003", TOUR_GARDEN_RESORT,    "liam.nguyen@gmail.com",     5, "Best holiday of my life. Everything was perfectly organized, from the airport pickup to the checkout. The spa treatments were heavenly.", "2026-05-02T09:44:33Z"},
        new Object[]{"rev-b-004", TOUR_DOLOMITES,        "emma.watson@yahoo.com",     5, "The Dolomites hike was breathtaking — literally! The views from the peaks are indescribable. Our guide Marco was knowledgeable and kept the group motivated even on the tough days.", "2026-04-18T17:05:22Z"},
        new Object[]{"rev-b-005", TOUR_DOLOMITES,        "priya.sharma@gmail.com",    4, "Incredible scenery and well-paced itinerary. The mountain huts were cozy and the food was hearty and delicious. I'd recommend packing extra layers though — it gets cold at night!", "2026-04-30T11:38:57Z"},
        new Object[]{"rev-b-006", TOUR_TROPICAL_CARIBE,  "michael.chen@hotmail.com",  5, "Tropical Caribe exceeded all expectations. The nightly entertainment was fantastic and the beach is genuinely one of the most beautiful I've ever seen. Great value too.", "2026-03-28T20:15:09Z"},
        new Object[]{"rev-b-007", TOUR_TROPICAL_CARIBE,  "sarah.mitchell@gmail.com",  3, "The resort itself is lovely but the all-inclusive food quality has slipped compared to previous visits. Still a good time and the location is unbeatable, but they should invest more in the dining experience.", "2026-04-05T13:22:44Z"},
        new Object[]{"rev-b-008", TOUR_CARIBBEAN_CRUISE, "carlos.ramos@outlook.com",  5, "10 days on the Caribbean was pure magic. Every island stop had something unique to offer. The crew was exceptionally friendly and the ship was spotless. The snorkeling excursion in Jamaica was a highlight!", "2026-05-10T08:55:31Z"},
        new Object[]{"rev-b-009", TOUR_CARIBBEAN_CRUISE, "liam.nguyen@gmail.com",     4, "Fantastic cruise experience. The itinerary was well thought out and left enough free time to explore each port at our own pace. Would have loved one more day in Barbados.", "2026-05-12T16:40:18Z"},
        new Object[]{"rev-b-010", TOUR_BARAHONA,         "emma.watson@yahoo.com",     4, "Barahona is a hidden gem and this tour did it justice. Far fewer tourists than Punta Cana which made it feel authentic. The whale watching was unforgettable.", "2026-04-12T10:30:00Z"},
        new Object[]{"rev-b-011", TOUR_ALPS,             "michael.chen@hotmail.com",  5, "The Swiss Alps hike was the most rewarding thing I've ever done. Challenging but not impossible — our guide was excellent at reading the group's pace. The views from the Jungfrau region defy description.", "2026-05-07T07:18:42Z"},
        new Object[]{"rev-b-012", TOUR_ALPS,             "priya.sharma@gmail.com",    5, "Stunning from start to finish. The alpine lodges were cozy and the meals were hearty. I came back a different person. Absolutely worth every penny.", "2026-05-14T15:27:53Z"},
        new Object[]{"rev-b-013", TOUR_MEDITERRANEAN,    "carlos.ramos@outlook.com",  5, "The Mediterranean cruise was dreamy. Athens, Santorini, Dubrovnik — every stop was postcard-perfect. The onboard dining was world-class.", "2026-04-25T19:44:07Z"},
        new Object[]{"rev-b-014", TOUR_MEDITERRANEAN,    "sarah.mitchell@gmail.com",  4, "Loved the itinerary and the history at every port. Santorini was crowded but the crew arranged private tours so we avoided the worst of it. Very professional operation.", "2026-05-01T12:11:29Z"}
    );

    private void seedRealisticReviews() {
        for (Object[] data : REVIEW_DATA) {
            String bookingId   = (String) data[0];
            String tourId      = (String) data[1];
            String authorEmail = (String) data[2];
            int rate           = (int)    data[3];
            String content     = (String) data[4];
            String createdAt   = (String) data[5];

            if (reviewRepository.findByBookingId(bookingId).isPresent()) {
                continue;
            }

            String authorName   = "Traveller";
            String authorUserId = "seed-" + bookingId;
            String authorImage  = null;

            for (String[] profile : REVIEWER_PROFILES) {
                if (profile[0].equals(authorEmail)) {
                    authorName   = profile[1] + " " + profile[2];
                    authorImage  = profile[3];
                    authorUserId = userRepository.findByEmailIgnoreCase(authorEmail)
                            .map(User::getId).orElse("seed-" + bookingId);
                    break;
                }
            }

            ReviewEntity review = new ReviewEntity();
            review.setId(UUID.randomUUID().toString());
            review.setBookingId(bookingId);
            review.setTourId(tourId);
            review.setAuthorUserId(authorUserId);
            review.setAuthorName(authorName);
            review.setAuthorImageUrl(authorImage);
            review.setCreatedAt(createdAt);
            review.setUpdatedAt(createdAt);
            review.setRate(rate);
            review.setReviewContent(content);
            review.setFlaggedForModeration(false);
            review.setStatus("Published");
            review.setModerationStatus("APPROVED");

            reviewRepository.save(review);
            log.info("Seeded review by {} for tour {}", authorName, tourId);
        }
    }

    private String nowUtc() {
        return LocalDateTime.now(ZoneOffset.UTC).toString() + "Z";
    }
}
