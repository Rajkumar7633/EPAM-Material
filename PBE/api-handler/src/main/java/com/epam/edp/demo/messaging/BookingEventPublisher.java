package com.epam.edp.demo.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.epam.edp.demo.config.RabbitMQConfig;

@Service
public class BookingEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(BookingEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public BookingEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(BookingEventMessage message) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ROUTING_KEY,
                    message);
            log.info("Published booking event: bookingId={}, state={}",
                    message.getBookingId(), message.getBookingState());
        } catch (Exception e) {
            log.error("Failed to publish booking event for bookingId={}: {}",
                    message.getBookingId(), e.getMessage());
        }
    }
}
