package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.booking.BookedTourDTO;
import com.epam.edp.demo.dto.booking.BookedTourListResponseDTO;
import com.epam.edp.demo.dto.booking.CreateBookingRequestDetailsDTO;
import com.epam.edp.demo.dto.booking.CreateBookingResponseDetailsDTO;
import com.epam.edp.demo.dto.booking.GuestsDTO;
import com.epam.edp.demo.dto.booking.PersonalDetailDTO;
import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.exception.TourFullyBookedException;
import com.epam.edp.demo.mapper.BookingMapper;
import com.epam.edp.demo.repository.BookingRepository;
import com.epam.edp.demo.repository.TourRepository;
import com.epam.edp.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import com.epam.edp.demo.service.S3DocumentService;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private TourRepository tourRepository;
    @Mock private UserRepository userRepository;
    @Mock private BookingMapper bookingMapper;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private S3DocumentService s3DocumentService;

    private BookingServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BookingServiceImpl(bookingRepository, tourRepository, userRepository, bookingMapper, eventPublisher, s3DocumentService);
    }

    private TourEntity buildTour() {
        TourEntity t = new TourEntity();
        t.setId("t1");
        t.setName("Paris Adventure");
        t.setHotelName("Grand Paris Hotel");
        t.setDurations(List.of("7 days"));
        t.setMealPlans(List.of("Breakfast (BB)"));
        t.setAdultsMaxValue(4);
        t.setChildrenMaxValue(2);
        t.setTotalMaxValue(5);
        t.setFreeCancelationDaysBefore(7);
        t.setPrice(Map.of("7 days", "$1400"));
        return t;
    }

    private User buildAgent() {
        return new User("agent@travel.com", "hash", "Agent", "Smith", Role.TRAVEL_AGENT);
    }

    private CreateBookingRequestDetailsDTO buildRequest() {
        CreateBookingRequestDetailsDTO req = new CreateBookingRequestDetailsDTO();
        req.setUserId("user1");
        req.setTourId("t1");
        req.setDate("2025-06-01");
        req.setDuration("7 days");
        req.setMealPlan("BB");
        GuestsDTO guests = new GuestsDTO();
        guests.setAdult(2);
        guests.setChildren(0);
        req.setGuests(guests);
        req.setPersonalDetails(null);
        return req;
    }

    @Test
    void createBooking_success_returnsResponse() {
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(userRepository.findByRole(Role.TRAVEL_AGENT)).thenReturn(List.of(buildAgent()));

        CreateBookingResponseDetailsDTO result = service.createBooking(buildRequest());

        assertNotNull(result);
        verify(bookingRepository).save(any(BookingEntity.class));
        assertNotNull(result.getFreeCancelation());
        assertTrue(result.getDetails().contains("Paris Adventure") || result.getDetails().contains("Grand Paris Hotel"));
    }

    @Test
    void createBooking_tourNotFound_throwsResourceNotFoundException() {
        when(tourRepository.findById("t1")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.createBooking(buildRequest()));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void createBooking_noAgentAvailable_throwsResourceNotFoundException() {
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(userRepository.findByRole(Role.TRAVEL_AGENT)).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class, () -> service.createBooking(buildRequest()));
    }

    @Test
    void createBooking_invalidDuration_throwsIllegalArgument() {
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        CreateBookingRequestDetailsDTO req = buildRequest();
        req.setDuration("30 days");

        assertThrows(IllegalArgumentException.class, () -> service.createBooking(req));
    }

    @Test
    void createBooking_invalidMealPlan_throwsIllegalArgument() {
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        CreateBookingRequestDetailsDTO req = buildRequest();
        req.setMealPlan("XY");

        assertThrows(IllegalArgumentException.class, () -> service.createBooking(req));
    }

    @Test
    void createBooking_tooManyAdults_throwsIllegalArgument() {
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        CreateBookingRequestDetailsDTO req = buildRequest();
        req.getGuests().setAdult(10);

        assertThrows(IllegalArgumentException.class, () -> service.createBooking(req));
    }

    @Test
    void createBooking_tooManyChildren_throwsIllegalArgument() {
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        CreateBookingRequestDetailsDTO req = buildRequest();
        req.getGuests().setChildren(10);

        assertThrows(IllegalArgumentException.class, () -> service.createBooking(req));
    }

    @Test
    void createBooking_totalGuestsExceedCapacity_throwsIllegalArgument() {
        TourEntity tour = buildTour();
        tour.setAdultsMaxValue(3);
        tour.setChildrenMaxValue(3);
        tour.setTotalMaxValue(4);
        when(tourRepository.findById("t1")).thenReturn(Optional.of(tour));
        CreateBookingRequestDetailsDTO req = buildRequest();
        req.getGuests().setAdult(3);
        req.getGuests().setChildren(3);

        assertThrows(IllegalArgumentException.class, () -> service.createBooking(req));
    }

    @Test
    void createBooking_tourFullyBooked_throwsTourFullyBookedException() {
        TourEntity tour = buildTour();
        tour.setTotalMaxValue(2);
        when(tourRepository.findById("t1")).thenReturn(Optional.of(tour));

        // Simulate 2 already-active guests filling all capacity
        BookingEntity existing = new BookingEntity();
        existing.setAdultCount(2);
        existing.setChildrenCount(0);
        when(bookingRepository.findByTourIdAndState("t1", "BOOKED")).thenReturn(List.of(existing));
        when(bookingRepository.findByTourIdAndState("t1", "CONFIRMED")).thenReturn(List.of());
        when(bookingRepository.findByTourIdAndState("t1", "STARTED")).thenReturn(List.of());

        CreateBookingRequestDetailsDTO req = buildRequest();
        req.getGuests().setAdult(1);
        req.getGuests().setChildren(0);

        assertThrows(TourFullyBookedException.class, () -> service.createBooking(req));
    }

    @Test
    void createBooking_withPersonalDetails_setsDetailsOnBooking() {
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(userRepository.findByRole(Role.TRAVEL_AGENT)).thenReturn(List.of(buildAgent()));

        CreateBookingRequestDetailsDTO req = buildRequest();
        PersonalDetailDTO pd = new PersonalDetailDTO();
        pd.setFirstName("John");
        pd.setLastName("Doe");
        req.setPersonalDetails(List.of(pd));

        CreateBookingResponseDetailsDTO result = service.createBooking(req);

        assertNotNull(result);
        verify(bookingRepository).save(any(BookingEntity.class));
    }

    @Test
    void createBooking_invalidDate_freeCancelationIsNull() {
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(userRepository.findByRole(Role.TRAVEL_AGENT)).thenReturn(List.of(buildAgent()));
        CreateBookingRequestDetailsDTO req = buildRequest();
        req.setDate("not-a-date");

        CreateBookingResponseDetailsDTO result = service.createBooking(req);

        assertNull(result.getFreeCancelation());
    }

    @Test
    void createBooking_tourWithNoHotelName_usesTourName() {
        TourEntity tour = buildTour();
        tour.setHotelName(null);
        when(tourRepository.findById("t1")).thenReturn(Optional.of(tour));
        when(userRepository.findByRole(Role.TRAVEL_AGENT)).thenReturn(List.of(buildAgent()));

        CreateBookingResponseDetailsDTO result = service.createBooking(buildRequest());

        assertTrue(result.getDetails().contains("Paris Adventure"));
    }

    @Test
    void createBooking_singleAdult_usesOneAdultLabel() {
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(userRepository.findByRole(Role.TRAVEL_AGENT)).thenReturn(List.of(buildAgent()));
        CreateBookingRequestDetailsDTO req = buildRequest();
        req.getGuests().setAdult(1);

        CreateBookingResponseDetailsDTO result = service.createBooking(req);

        assertTrue(result.getDetails().contains("1 adult"));
    }

    @Test
    void createBooking_bbMealPlan_displaysBreakfast() {
        when(tourRepository.findById("t1")).thenReturn(Optional.of(buildTour()));
        when(userRepository.findByRole(Role.TRAVEL_AGENT)).thenReturn(List.of(buildAgent()));

        CreateBookingResponseDetailsDTO result = service.createBooking(buildRequest());

        assertTrue(result.getDetails().contains("Breakfast (BB)"));
    }

    @Test
    void getBookingsByUser_nullUserId_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getBookingsByUser(null));
    }

    @Test
    void getBookingsByUser_blankUserId_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getBookingsByUser("   "));
    }

    @Test
    void getBookingsByUser_injectionInUserId_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getBookingsByUser("' OR '1'='1'; DROP TABLE users; --"));
    }

    @Test
    void getBookingsByUser_returnsBookingsWithTourName() {
        BookingEntity booking = new BookingEntity();
        booking.setId("b1");
        booking.setTourId("t1");
        booking.setTravelAgentId("agent1");

        TourEntity tour = buildTour();
        User agent = buildAgent();

        BookedTourDTO dto = new BookedTourDTO();
        dto.setId("b1");
        dto.setName("Paris Adventure");

        booking.setUserId("user1");
        when(bookingRepository.findByUserId("user1")).thenReturn(List.of(booking));
        when(tourRepository.findById("t1")).thenReturn(Optional.of(tour));
        when(userRepository.findById("agent1")).thenReturn(Optional.of(agent));
        when(userRepository.findById("user1")).thenReturn(Optional.empty());
        when(bookingMapper.toBookedTourDto(booking, tour, agent, null)).thenReturn(dto);

        BookedTourListResponseDTO result = service.getBookingsByUser("user1");

        assertEquals(1, result.getBookings().size());
    }

    @Test
    void getBookingsByUser_missingTour_bookingFiltered() {
        BookingEntity booking = new BookingEntity();
        booking.setId("b1");
        booking.setTourId("missing");
        booking.setTravelAgentId(null);

        BookedTourDTO dto = new BookedTourDTO();
        // name is null — should be filtered out

        when(bookingRepository.findByUserId("user1")).thenReturn(List.of(booking));
        when(tourRepository.findById("missing")).thenReturn(Optional.empty());
        when(bookingMapper.toBookedTourDto(booking, null, null, null)).thenReturn(dto);

        BookedTourListResponseDTO result = service.getBookingsByUser("user1");

        assertTrue(result.getBookings().isEmpty());
    }

    @Test
    void getBookingsByUser_emptyList_returnsEmptyResponse() {
        when(bookingRepository.findByUserId("user1")).thenReturn(Collections.emptyList());

        BookedTourListResponseDTO result = service.getBookingsByUser("user1");

        assertTrue(result.getBookings().isEmpty());
    }
}
