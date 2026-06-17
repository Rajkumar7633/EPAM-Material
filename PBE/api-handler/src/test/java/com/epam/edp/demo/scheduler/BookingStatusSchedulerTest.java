package com.epam.edp.demo.scheduler;

import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingStatusSchedulerTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private ApplicationEventPublisher eventPublisher;

    private BookingStatusScheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new BookingStatusScheduler(bookingRepository, eventPublisher);
    }

    private BookingEntity booking(String id, String state, String date, String duration) {
        BookingEntity b = new BookingEntity();
        b.setId(id);
        b.setState(state);
        b.setDate(date);
        b.setDuration(duration);
        return b;
    }

    @Test
    void confirmedBooking_startDatePast_transitionsToStarted() {
        String yesterday = LocalDate.now().minusDays(1).toString();
        BookingEntity b = booking("b1", "CONFIRMED", yesterday, "7 days");

        when(bookingRepository.findByState("CONFIRMED")).thenReturn(List.of(b));
        when(bookingRepository.findByState("STARTED")).thenReturn(Collections.emptyList());

        scheduler.updateBookingStatuses();

        assertEquals("STARTED", b.getState());
        verify(bookingRepository).save(b);
    }

    @Test
    void confirmedBooking_startDateFuture_noTransition() {
        String tomorrow = LocalDate.now().plusDays(1).toString();
        BookingEntity b = booking("b1", "CONFIRMED", tomorrow, "7 days");

        when(bookingRepository.findByState("CONFIRMED")).thenReturn(List.of(b));
        when(bookingRepository.findByState("STARTED")).thenReturn(Collections.emptyList());

        scheduler.updateBookingStatuses();

        assertEquals("CONFIRMED", b.getState());
        verify(bookingRepository, never()).save(b);
    }

    @Test
    void startedBooking_endDatePast_transitionsToFinished() {
        String tenDaysAgo = LocalDate.now().minusDays(10).toString();
        BookingEntity b = booking("b1", "STARTED", tenDaysAgo, "7 days");

        when(bookingRepository.findByState("CONFIRMED")).thenReturn(Collections.emptyList());
        when(bookingRepository.findByState("STARTED")).thenReturn(List.of(b));

        scheduler.updateBookingStatuses();

        assertEquals("FINISHED", b.getState());
        verify(bookingRepository).save(b);
    }

    @Test
    void startedBooking_endDateFuture_noTransition() {
        String yesterday = LocalDate.now().minusDays(1).toString();
        BookingEntity b = booking("b1", "STARTED", yesterday, "30 days");

        when(bookingRepository.findByState("CONFIRMED")).thenReturn(Collections.emptyList());
        when(bookingRepository.findByState("STARTED")).thenReturn(List.of(b));

        scheduler.updateBookingStatuses();

        assertEquals("STARTED", b.getState());
        verify(bookingRepository, never()).save(b);
    }

    @Test
    void confirmedBooking_invalidDate_skips() {
        BookingEntity b = booking("b1", "CONFIRMED", "not-a-date", "7 days");

        when(bookingRepository.findByState("CONFIRMED")).thenReturn(List.of(b));
        when(bookingRepository.findByState("STARTED")).thenReturn(Collections.emptyList());

        scheduler.updateBookingStatuses();

        assertEquals("CONFIRMED", b.getState());
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void startedBooking_nullDuration_usesStartDateAsEndDate() {
        String yesterday = LocalDate.now().minusDays(1).toString();
        BookingEntity b = booking("b1", "STARTED", yesterday, null);

        when(bookingRepository.findByState("CONFIRMED")).thenReturn(Collections.emptyList());
        when(bookingRepository.findByState("STARTED")).thenReturn(List.of(b));

        scheduler.updateBookingStatuses();

        assertEquals("FINISHED", b.getState());
    }

    @Test
    void startedBooking_invalidDuration_usesStartDateAsEndDate() {
        String yesterday = LocalDate.now().minusDays(1).toString();
        BookingEntity b = booking("b1", "STARTED", yesterday, "invalid");

        when(bookingRepository.findByState("CONFIRMED")).thenReturn(Collections.emptyList());
        when(bookingRepository.findByState("STARTED")).thenReturn(List.of(b));

        scheduler.updateBookingStatuses();

        assertEquals("FINISHED", b.getState());
    }

    @Test
    void emptyLists_noSaveCalled() {
        when(bookingRepository.findByState("CONFIRMED")).thenReturn(Collections.emptyList());
        when(bookingRepository.findByState("STARTED")).thenReturn(Collections.emptyList());

        scheduler.updateBookingStatuses();

        verify(bookingRepository, never()).save(any());
    }
}
