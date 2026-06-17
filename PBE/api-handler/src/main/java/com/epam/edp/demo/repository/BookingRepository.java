package com.epam.edp.demo.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.epam.edp.demo.entity.BookingEntity;

@Repository
public interface BookingRepository extends MongoRepository<BookingEntity, String> {
    List<BookingEntity> findByUserId(String userId);
    List<BookingEntity> findByState(String state);
    List<BookingEntity> findByTourIdAndState(String tourId, String state);
    List<BookingEntity> findByTravelAgentId(String travelAgentId);
}
