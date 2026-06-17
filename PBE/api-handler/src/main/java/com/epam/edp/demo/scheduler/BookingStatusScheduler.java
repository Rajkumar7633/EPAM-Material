package com.epam.edp.demo.scheduler;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.event.BookingStateChangeEvent;
import com.epam.edp.demo.repository.BookingRepository;

@Component
public class BookingStatusScheduler {

    private static final Logger log = LoggerFactory.getLogger(BookingStatusScheduler.class);
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private final BookingRepository bookingRepository;
    private final ApplicationEventPublisher eventPublisher;

    public BookingStatusScheduler(
            BookingRepository bookingRepository,
            ApplicationEventPublisher eventPublisher) {
        this.bookingRepository = bookingRepository;
        this.eventPublisher = eventPublisher;
    }

    @Scheduled(fixedRate = 3600000)
    public void updateBookingStatuses() {
        LocalDate today = LocalDate.now();

        List<BookingEntity> confirmedBookings = bookingRepository.findByState("CONFIRMED");
        for (BookingEntity booking : confirmedBookings) {
            try {
                LocalDate startDate = LocalDate.parse(booking.getDate(), ISO);
                if (!today.isBefore(startDate)) {
                    booking.setState("STARTED");
                    bookingRepository.save(booking);
                    eventPublisher.publishEvent(new BookingStateChangeEvent(this, booking, "CONFIRMED"));
                    log.info("Booking {} transitioned to STARTED", booking.getId());
                }
            } catch (DateTimeParseException e) {
                log.warn("Could not parse date for booking {}: {}", booking.getId(), booking.getDate());
            }
        }

        List<BookingEntity> startedBookings = bookingRepository.findByState("STARTED");
        for (BookingEntity booking : startedBookings) {
            try {
                LocalDate startDate = LocalDate.parse(booking.getDate(), ISO);
                LocalDate endDate = computeEndDate(startDate, booking.getDuration());
                if (!today.isBefore(endDate)) {
                    booking.setState("FINISHED");
                    bookingRepository.save(booking);
                    eventPublisher.publishEvent(new BookingStateChangeEvent(this, booking, "STARTED"));
                    log.info("Booking {} transitioned to FINISHED", booking.getId());
                }
            } catch (DateTimeParseException e) {
                log.warn("Could not parse date for booking {}: {}", booking.getId(), booking.getDate());
            }
        }

    }

    private LocalDate computeEndDate(LocalDate startDate, String duration) {
        if (duration == null) return startDate;
        try {
            int days = Integer.parseInt(duration.replaceAll("[^0-9]", ""));
            return startDate.plusDays(days);
        } catch (NumberFormatException e) {
            return startDate;
        }
    }
}
