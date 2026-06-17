package com.epam.edp.demo.repository.impl;

import com.epam.edp.demo.entity.ReviewEntity;
import com.epam.edp.demo.repository.ReviewRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ReviewRepositoryImpl implements ReviewRepository {

    private final MongoTemplate mongoTemplate;

    public ReviewRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
        seedIfEmpty();
    }

    @Override
    public List<ReviewEntity> findByTourId(String tourId) {
        Query query = new Query(Criteria.where("tourId").is(tourId)
                .and("flaggedForModeration").ne(true)
                .and("status").ne("Hidden"));
        return mongoTemplate.find(query, ReviewEntity.class);
    }

    @Override
    public Optional<ReviewEntity> findByBookingId(String bookingId) {
        Query query = new Query(Criteria.where("bookingId").is(bookingId));
        return Optional.ofNullable(mongoTemplate.findOne(query, ReviewEntity.class));
    }

    @Override
    public List<ReviewEntity> findByTourIdAndStatus(String tourId, String status) {
        Criteria tourCriteria = Criteria.where("tourId").is(tourId);
        Criteria statusCriteria;
        if ("Published".equals(status)) {
            // Also include legacy documents where status was never stored (treat as Published)
            statusCriteria = new Criteria().orOperator(
                    Criteria.where("status").is("Published"),
                    Criteria.where("status").exists(false),
                    Criteria.where("status").isNull()
            );
        } else {
            statusCriteria = Criteria.where("status").is(status);
        }
        Query query = new Query(new Criteria().andOperator(tourCriteria, statusCriteria));
        return mongoTemplate.find(query, ReviewEntity.class);
    }

    @Override
    public List<ReviewEntity> findAll() {
        return mongoTemplate.findAll(ReviewEntity.class);
    }

    @Override
    public List<ReviewEntity> findByRate(int rate) {
        Query query = new Query(Criteria.where("rate").is(rate));
        return mongoTemplate.find(query, ReviewEntity.class);
    }

    @Override
    public Optional<ReviewEntity> findById(String id) {
        return Optional.ofNullable(mongoTemplate.findById(id, ReviewEntity.class));
    }

    @Override
    public ReviewEntity save(ReviewEntity review) {
        return mongoTemplate.save(review);
    }

    private void seedIfEmpty() {
        long count = mongoTemplate.count(new Query(), ReviewEntity.class);
        if (count > 0) {
            return;
        }

        // Garden Resort & Spa
        addReview("rev-101", "123e4567-e89b-12d3-a456-426614174001", "Anna",
                "2026-04-01", 5,
                "Garden Resort & Spa is a true paradise. The beach is pristine and the spa treatments are world-class. Perfect vacation!");
        addReview("rev-102", "123e4567-e89b-12d3-a456-426614174001", "Michael",
                "2026-03-15", 5,
                "Absolutely stunning resort. The ocean-view room was breathtaking and the staff went above and beyond to make us feel welcome.");
        addReview("rev-103", "123e4567-e89b-12d3-a456-426614174001", "Sarah",
                "2026-02-20", 4,
                "Beautiful pools and private beach. The all-inclusive package is great value. Food quality was excellent across all restaurants.");
        addReview("rev-104", "123e4567-e89b-12d3-a456-426614174001", "Thomas",
                "2026-01-28", 5,
                "Spent 10 days here and didn't want to leave. The spa is incredible, the beach is spotless, and the cocktails are amazing!");
        addReview("rev-105", "123e4567-e89b-12d3-a456-426614174001", "Elena",
                "2025-12-10", 5,
                "Best resort experience of my life. The garden views from the balcony are magical at sunrise. Already planning to return next year.");

        // Dolomites Hike
        addReview("rev-201", "123e4567-e89b-12d3-a456-426614174002", "David",
                "2026-03-06", 5,
                "Incredible experience! The huts were cozy, and hiking the Brenta Dolomites was beyond breathtaking. Highly recommended for adventure seekers!");
        addReview("rev-202", "123e4567-e89b-12d3-a456-426614174002", "Maria",
                "2026-02-15", 5,
                "Absolutely stunning scenery. The guide was knowledgeable and the group was perfectly sized. Would do it again in a heartbeat!");
        addReview("rev-203", "123e4567-e89b-12d3-a456-426614174002", "James",
                "2026-01-20", 4,
                "Great hike with spectacular views. The mountain huts were basic but charming. Highly recommend for fit hikers.");
        addReview("rev-204", "123e4567-e89b-12d3-a456-426614174002", "Sophie",
                "2025-12-10", 5,
                "The transfer from Milan was seamless and the small group made the experience very personal. A trip I'll never forget!");
        addReview("rev-205", "123e4567-e89b-12d3-a456-426614174002", "Lucas",
                "2025-11-28", 4,
                "Beautiful mountains and great company. The food in the huts was surprisingly good. Highly recommended for nature lovers.");

        // Tropical Caribe
        addReview("rev-301", "123e4567-e89b-12d3-a456-426614174003", "Carlos",
                "2026-03-20", 5,
                "Tropical Caribe exceeded all expectations. Vibrant atmosphere, friendly staff, and amazing Caribbean food. Will return!");
        addReview("rev-302", "123e4567-e89b-12d3-a456-426614174003", "Isabelle",
                "2026-02-14", 4,
                "Great beachfront hotel with lively entertainment every night. The half-board option was more than enough food. Loved every moment.");
        addReview("rev-303", "123e4567-e89b-12d3-a456-426614174003", "Marco",
                "2026-01-05", 5,
                "The Caribbean vibe here is unmatched. Friendly locals, warm water, and the best rum cocktails I've ever had. Absolutely fantastic!");
        addReview("rev-304", "123e4567-e89b-12d3-a456-426614174003", "Nina",
                "2025-12-22", 4,
                "Beautiful direct beach access and the live shows were entertaining. The all-inclusive package offered great variety. Highly recommend.");

        // Caribbean Cruise
        addReview("rev-401", "123e4567-e89b-12d3-a456-426614174004", "Emily",
                "2026-04-15", 5,
                "The Caribbean cruise was a dream! Every island stop was more beautiful than the last. The all-inclusive package was excellent value.");
        addReview("rev-402", "123e4567-e89b-12d3-a456-426614174004", "Robert",
                "2026-03-01", 5,
                "Seven island stops in 10 days — each one incredible. The onboard casino and spa were a nice touch for the evenings at sea.");
        addReview("rev-403", "123e4567-e89b-12d3-a456-426614174004", "Priya",
                "2026-02-10", 5,
                "Shore excursions were brilliant. Snorkeling in crystal-clear water, exploring old towns — this cruise has it all. Highly recommend!");
        addReview("rev-404", "123e4567-e89b-12d3-a456-426614174004", "Oliver",
                "2026-01-18", 4,
                "Great cruise experience. The cabin was comfortable and the restaurants onboard were excellent. Would upgrade to AI package next time.");

        // Barahona Beach Escape
        addReview("rev-501", "123e4567-e89b-12d3-a456-426614174005", "Lucia",
                "2026-03-28", 4,
                "Barahona is a hidden gem! The beach was completely secluded and the whale watching excursion was absolutely unforgettable.");
        addReview("rev-502", "123e4567-e89b-12d3-a456-426614174005", "Ahmed",
                "2026-02-17", 5,
                "So glad I found this place. Unspoiled nature, warm hospitality, and food made from locally sourced ingredients. Truly authentic!");
        addReview("rev-503", "123e4567-e89b-12d3-a456-426614174005", "Hannah",
                "2026-01-30", 4,
                "Perfect escape from the crowds. Barahona is raw, natural beauty at its best. The snorkeling and hiking were exceptional.");
        addReview("rev-504", "123e4567-e89b-12d3-a456-426614174005", "Diego",
                "2025-12-05", 3,
                "Beautiful location but the hotel amenities are simple. Come here for the nature, not the luxury. Still a wonderful experience overall.");

        // Swiss Alps Hike
        addReview("rev-601", "123e4567-e89b-12d3-a456-426614174006", "Katarina",
                "2026-04-02", 5,
                "Conquering the Swiss Alps was a life-changing experience. The certified guide was exceptional and the alpine lodges were cozy and warm.");
        addReview("rev-602", "123e4567-e89b-12d3-a456-426614174006", "Henrik",
                "2026-03-10", 5,
                "Crystal-clear mountain lakes, snow-capped peaks, charming villages — Switzerland delivered everything I dreamed of. Breathtaking!");
        addReview("rev-603", "123e4567-e89b-12d3-a456-426614174006", "Yuki",
                "2026-02-22", 5,
                "The most challenging hike I've done but also the most rewarding. Small group of 10 made it feel very personal. Cannot recommend enough.");
        addReview("rev-604", "123e4567-e89b-12d3-a456-426614174006", "Stefan",
                "2026-01-14", 4,
                "Stunning Alpine scenery and excellent organization. The full-board option means you never go hungry after a long day of hiking. Great value.");

        // Mediterranean Cruise
        addReview("rev-701", "123e4567-e89b-12d3-a456-426614174007", "Isabella",
                "2026-04-10", 5,
                "Barcelona, Rome, Athens, Dubrovnik — this cruise is a history lover's dream. Guided shore tours were incredibly well organized.");
        addReview("rev-702", "123e4567-e89b-12d3-a456-426614174007", "François",
                "2026-03-18", 5,
                "The infinity pool with a sea view is something I'll never forget. Fine dining and a world-class spa on top of stunning destinations. Perfect!");
        addReview("rev-703", "123e4567-e89b-12d3-a456-426614174007", "Amelia",
                "2026-02-25", 4,
                "Wonderful cruise through the Mediterranean. Each port had something unique to offer. The all-inclusive dining was exceptional quality.");
        addReview("rev-704", "123e4567-e89b-12d3-a456-426614174007", "Giovanni",
                "2026-01-20", 5,
                "As an Italian, I was skeptical about a cruise stopping in Rome — but the guided excursion was brilliant. The whole trip was magnificent!");
    }

    private void addReview(String id, String tourId, String author,
                           String date, int rate, String content) {
        ReviewEntity r = new ReviewEntity();
        r.setId(id);
        r.setTourId(tourId);
        r.setAuthorName(author);
        r.setCreatedAt(date);
        r.setRate(rate);
        r.setReviewContent(content);
        r.setStatus("Published");
        mongoTemplate.insert(r);
    }
}
