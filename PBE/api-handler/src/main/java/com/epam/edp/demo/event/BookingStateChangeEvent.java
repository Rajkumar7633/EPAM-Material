package com.epam.edp.demo.event;

import org.springframework.context.ApplicationEvent;

import com.epam.edp.demo.entity.BookingEntity;

public class BookingStateChangeEvent extends ApplicationEvent {

    private static final long serialVersionUID = 1L;

    private final transient BookingEntity booking;
    private final String previousState;

    public BookingStateChangeEvent(Object source, BookingEntity booking, String previousState) {
        super(source);
        this.booking = booking;
        this.previousState = previousState;
    }

    public BookingEntity getBooking() { return booking; }
    public String getPreviousState() { return previousState; }
}
