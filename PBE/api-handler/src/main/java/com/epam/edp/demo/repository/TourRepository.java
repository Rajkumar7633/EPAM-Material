package com.epam.edp.demo.repository;

import com.epam.edp.demo.entity.TourEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TourRepository extends MongoRepository<TourEntity, String> {
}
