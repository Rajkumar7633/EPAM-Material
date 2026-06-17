package com.epam.edp.demo.testsupport;

import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.entity.ReviewEntity;
import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.entity.UserEntity;

import java.util.List;
import java.util.Map;

/**
 * Shared test fixtures to avoid duplicating entity-building boilerplate
 * across multiple test classes.
 */
public final class TestFixtures {

    private TestFixtures() {
        // utility class
    }

    public static TourEntity tour(String id, String destination, String tourType, double rating,
            List<String> startDates, List<String> durations,
            List<String> mealPlans, Map<String, String> price,
            int adultsMax, int childrenMax, int totalMax, int cancelDaysBefore) {
        TourEntity t = new TourEntity();
        t.setId(id);
        t.setName("Tour " + id);
        t.setDestination(destination);
        t.setTourType(tourType);
        t.setRating(rating);
        t.setStartDates(startDates);
        t.setDurations(durations);
        t.setMealPlans(mealPlans);
        t.setPrice(price);
        t.setAdultsMaxValue(adultsMax);
        t.setChildrenMaxValue(childrenMax);
        t.setTotalMaxValue(totalMax);
        t.setFreeCancelationDaysBefore(cancelDaysBefore);
        t.setImageUrls(List.of("https://example.com/img.jpg"));
        t.setReviewCount(5);
        return t;
    }

    public static UserEntity user(String id, String firstName, String lastName, String email, String role) {
        UserEntity u = new UserEntity();
        u.setId(id);
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setEmail(email);
        u.setRole(role);
        return u;
    }

    public static ReviewEntity review(String id, String tourId, String author, String date, int rate) {
        ReviewEntity r = new ReviewEntity();
        r.setId(id);
        r.setTourId(tourId);
        r.setAuthorName(author);
        r.setCreatedAt(date);
        r.setRate(rate);
        r.setReviewContent("Some content");
        r.setAuthorImageUrl("https://example.com/img.jpg");
        return r;
    }

    public static BookingEntity booking(String id, String userId, String tourId, String agentId) {
        BookingEntity b = new BookingEntity();
        b.setId(id);
        b.setUserId(userId);
        b.setTourId(tourId);
        b.setTravelAgentId(agentId);
        b.setState("BOOKED");
        return b;
    }
}

