package com.epam.edp.demo.repository.impl;

import com.epam.edp.demo.repository.BookingRepository;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * Minimal Spring Boot config for {@link BookingRepositoryImplTest}, so the test slice
 * does not bootstrap {@link com.epam.edp.demo.DemoApplication} and every Mongo repository.
 */
@SpringBootConfiguration
@EnableMongoRepositories(
        basePackages = "com.epam.edp.demo.repository",
        includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = BookingRepository.class))
public class BookingRepositoryMongoTestApplication {
}
