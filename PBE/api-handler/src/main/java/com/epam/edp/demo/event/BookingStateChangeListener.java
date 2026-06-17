package com.epam.edp.demo.event;

import java.time.Instant;
import java.util.UUID;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.entity.TourBookingStatEntity;
import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.messaging.BookingEventMessage;
import com.epam.edp.demo.messaging.BookingEventPublisher;
import com.epam.edp.demo.repository.TourBookingStatRepository;
import com.epam.edp.demo.repository.TourRepository;
import com.epam.edp.demo.repository.UserRepository;

@Component
public class BookingStateChangeListener {

    private final TourBookingStatRepository statRepository;
    private final TourRepository tourRepository;
    private final UserRepository userRepository;
    private final BookingEventPublisher eventPublisher;

    public BookingStateChangeListener(
            TourBookingStatRepository statRepository,
            TourRepository tourRepository,
            UserRepository userRepository,
            BookingEventPublisher eventPublisher) {
        this.statRepository = statRepository;
        this.tourRepository = tourRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Async
    @EventListener
    public void handleBookingStateChange(BookingStateChangeEvent event) {
        BookingEntity booking = event.getBooking();
        Instant capturedAt = Instant.now();

        TourBookingStatEntity stat = new TourBookingStatEntity();
        stat.setId(UUID.randomUUID().toString());
        stat.setBookingId(booking.getId());
        stat.setTourId(booking.getTourId());
        stat.setTravelAgentId(booking.getTravelAgentId());
        stat.setAdultCount(booking.getAdultCount());
        stat.setChildrenCount(booking.getChildrenCount());
        stat.setState(booking.getState());
        stat.setCapturedAt(capturedAt);
        statRepository.save(stat);

        BookingEventMessage message = buildEnrichedMessage(booking, event.getPreviousState(), capturedAt);
        eventPublisher.publish(message);
    }

    private BookingEventMessage buildEnrichedMessage(BookingEntity booking, String previousState, Instant capturedAt) {
        TourEntity tour = tourRepository.findById(booking.getTourId()).orElse(null);
        User agent = booking.getTravelAgentId() != null
                ? userRepository.findById(booking.getTravelAgentId()).orElse(null)
                : null;

        String[] location = parseDestination(tour != null ? tour.getDestination() : null);

        BookingEventMessage msg = new BookingEventMessage();
        msg.setBookingId(booking.getId());
        msg.setTourId(booking.getTourId());
        msg.setTourName(tour != null ? tour.getName() : "Unknown");
        msg.setCountry(location[1]);
        msg.setResort(location[0]);
        msg.setTravelAgentId(booking.getTravelAgentId());
        msg.setAgentName(agent != null ? agent.getFirstName() + " " + agent.getLastName() : "Unknown");
        msg.setAgentEmail(agent != null ? agent.getEmail() : "");
        msg.setAdultCount(booking.getAdultCount());
        msg.setChildrenCount(booking.getChildrenCount());
        msg.setTotalClients(booking.getAdultCount() + booking.getChildrenCount());
        msg.setTourRating(tour != null ? tour.getRating() : 0.0);
        msg.setBookingState(booking.getState());
        msg.setPreviousState(previousState);
        msg.setBookingDate(booking.getDate());
        msg.setCapturedAt(capturedAt.toString());

        return msg;
    }

    private String[] parseDestination(String destination) {
        if (destination == null || destination.isBlank()) {
            return new String[]{"Unknown", "Unknown"};
        }
        int lastComma = destination.lastIndexOf(',');
        if (lastComma == -1) {
            return new String[]{destination.trim(), destination.trim()};
        }
        return new String[]{
                destination.substring(0, lastComma).trim(),
                destination.substring(lastComma + 1).trim()
        };
    }
}
