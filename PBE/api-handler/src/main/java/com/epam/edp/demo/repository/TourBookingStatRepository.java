package com.epam.edp.demo.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.epam.edp.demo.entity.TourBookingStatEntity;

public interface TourBookingStatRepository extends MongoRepository<TourBookingStatEntity, String> {

    List<TourBookingStatEntity> findByCapturedAtBetween(Instant start, Instant end);
}
