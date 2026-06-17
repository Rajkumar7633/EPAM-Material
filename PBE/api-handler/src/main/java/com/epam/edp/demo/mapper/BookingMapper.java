package com.epam.edp.demo.mapper;



import java.time.LocalDate;

import java.time.format.DateTimeFormatter;

import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;



import org.springframework.stereotype.Component;



import com.epam.edp.demo.domain.User;

import com.epam.edp.demo.dto.booking.BookedTourDTO;

import com.epam.edp.demo.dto.booking.BookingDetailResponseDTO;
import com.epam.edp.demo.dto.booking.CustomerDetailsDTO;
import com.epam.edp.demo.dto.booking.PassengerDTO;
import com.epam.edp.demo.dto.booking.PendingChangeRequestDTO;
import com.epam.edp.demo.dto.booking.TourDetailsInBookingDTO;

import com.epam.edp.demo.dto.booking.TravelAgentDTO;

import com.epam.edp.demo.entity.BookingEntity;

import com.epam.edp.demo.entity.TourEntity;



@Component

public class BookingMapper {



    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private static final DateTimeFormatter FREE_CANCEL_DISPLAY =

            DateTimeFormatter.ofPattern("MMMM d, yyyy");



    private static final Map<String, String> MEAL_CODE_TO_DISPLAY = Map.of(

            "BB", "Breakfast (BB)",

            "HB", "Half-board (HB)",

            "FB", "Full-board (FB)",

            "AI", "All inclusive (AI)"

    );



    public BookedTourDTO toBookedTourDto(

            BookingEntity booking, TourEntity tour, User agent, User customer) {

        BookedTourDTO dto = new BookedTourDTO();

        dto.setId(booking.getId());

        dto.setTourId(booking.getTourId());

        dto.setState(booking.getState());

        if (tour == null) {

            return dto;

        }

        dto.setTourImageUrl(tour.getImageUrls().isEmpty() ? null : tour.getImageUrls().get(0));

        dto.setName(tour.getName());

        dto.setDestination(tour.getDestination());

        dto.setTourType(tour.getTourType());

        dto.setTourDetails(buildTourDetails(booking, tour));

        dto.setTravelAgent(buildTravelAgent(agent));

        dto.setCustomerDetails(buildCustomerDetails(booking, customer));

        dto.setFreeCancelation(computeFreeCancelationDeadline(booking.getDate(), tour));

        dto.setCanceledBy(booking.getCanceledBy());

        dto.setCancelReason(booking.getCancelReason());

        dto.setPassengers(buildPassengers(booking));
        dto.setDocumentUrls(booking.getDocumentUrls() != null ? booking.getDocumentUrls() : new ArrayList<>());
        dto.setDocumentCount(booking.getDocumentCount());

        dto.setPendingChangeRequest(buildPendingChangeRequest(booking));

        return dto;

    }



    private TourDetailsInBookingDTO buildTourDetails(BookingEntity booking, TourEntity tour) {

        String formattedDate = formatDisplayDate(booking.getDate()) + " (" + booking.getDuration() + ")";

        String mealDisplay = MEAL_CODE_TO_DISPLAY.getOrDefault(booking.getMealPlan(), booking.getMealPlan());

        String guestsStr = buildGuestsLabel(booking);

        String totalPrice = computeTotalPrice(tour, booking.getDuration(), booking.getAdultCount());

        int docCount = booking.getDocumentCount();

        String documents = docCount + (docCount == 1 ? " item" : " items");



        return new TourDetailsInBookingDTO(

                formattedDate,

                mealDisplay,

                guestsStr,

                totalPrice,

                documents,

                booking.getDate(),

                tour.getFreeCancelationDaysBefore(),

                formatDisplayDate(booking.getDate()),

                formatDurationLabel(booking.getDuration()));

    }

    private List<PassengerDTO> buildPassengers(BookingEntity booking) {
        List<PassengerDTO> result = new ArrayList<>();
        if (booking.getPersonalDetails() == null) return result;
        for (Map<String, String> pd : booking.getPersonalDetails()) {
            String first = pd.getOrDefault("firstName", "");
            String last = pd.getOrDefault("lastName", "");
            if (!first.isBlank() || !last.isBlank()) {
                result.add(new PassengerDTO(first, last));
            }
        }
        return result;
    }

    private TourDetailsInBookingDTO buildTourDetailsWithoutTour(BookingEntity booking) {
        String formattedDate = formatDisplayDate(booking.getDate())
                + (booking.getDuration() != null ? " (" + booking.getDuration() + ")" : "");
        String mealDisplay = MEAL_CODE_TO_DISPLAY.getOrDefault(
                booking.getMealPlan(), booking.getMealPlan());
        int docCount = booking.getDocumentCount();
        String documents = docCount + (docCount == 1 ? " item" : " items");

        return new TourDetailsInBookingDTO(
                formattedDate,
                mealDisplay,
                buildGuestsLabel(booking),
                "N/A",
                documents,
                booking.getDate(),
                null,
                formatDisplayDate(booking.getDate()),
                formatDurationLabel(booking.getDuration()));
    }

    private String resolveCustomerEmail(BookingEntity booking, User customer) {
        String contactEmail = booking.getContactEmail();
        if (contactEmail != null && !contactEmail.isBlank()) {
            return contactEmail;
        }
        String customerEmail = customer != null ? customer.getEmail() : null;
        if (customerEmail != null && !customerEmail.isBlank()) {
            return customerEmail;
        }
        return findEmailInPersonalDetails(booking.getPersonalDetails());
    }

    private String findEmailInPersonalDetails(List<Map<String, String>> personalDetails) {
        if (personalDetails == null) {
            return "";
        }
        return personalDetails.stream()
                .map(pd -> pd.get("email"))
                .filter(email -> email != null && !email.isBlank())
                .findFirst()
                .orElse("");
    }

    private String formatDurationLabel(String duration) {
        if (duration == null || duration.isBlank()) {
            return null;
        }
        String trimmed = duration.trim();
        if (trimmed.matches("\\d+")) {
            return trimmed + " days";
        }
        return trimmed;
    }



    private CustomerDetailsDTO buildCustomerDetails(BookingEntity booking, User customer) {

        String guestsStr = buildGuestsLabel(booking);

        String name = resolveCustomerName(booking, customer);

        String email = resolveCustomerEmail(booking, customer);

        int docCount = booking.getDocumentCount();

        String documents = docCount + (docCount == 1 ? " item" : " items");

        return new CustomerDetailsDTO(name, email, guestsStr, documents);

    }



    private String buildGuestsLabel(BookingEntity booking) {

        String guestName = "";

        if (booking.getPersonalDetails() != null && !booking.getPersonalDetails().isEmpty()) {

            Map<String, String> first = booking.getPersonalDetails().get(0);

            guestName = first.getOrDefault("firstName", "") + " "

                    + first.getOrDefault("lastName", "");

        }

        String adultLabel = booking.getAdultCount() == 1

                ? "1 adult"

                : booking.getAdultCount() + " adults";

        if (booking.getChildrenCount() > 0) {

            adultLabel += ", " + booking.getChildrenCount() + " children";

        }

        return guestName.isBlank() ? adultLabel : guestName.trim() + " (" + adultLabel + ")";

    }



    private String resolveCustomerName(BookingEntity booking, User customer) {

        if (booking.getPersonalDetails() != null && !booking.getPersonalDetails().isEmpty()) {

            Map<String, String> first = booking.getPersonalDetails().get(0);

            String name = (first.getOrDefault("firstName", "") + " "

                    + first.getOrDefault("lastName", "")).trim();

            if (!name.isBlank()) {

                return name;

            }

        }

        if (customer != null) {

            return customer.fullName();

        }

        return "";

    }



    private TravelAgentDTO buildTravelAgent(User agent) {

        if (agent == null) {

            return null;

        }

        return new TravelAgentDTO(

                agent.getFirstName() + " " + agent.getLastName(),

                agent.getEmail(),

                agent.getPhone(),

                agent.getMessengerLink());

    }



    private String formatDisplayDate(String isoDate) {

        try {

            return LocalDate.parse(isoDate, ISO).format(DISPLAY);

        } catch (DateTimeParseException e) {

            return isoDate;

        }

    }



    public BookingDetailResponseDTO toBookingDetailResponse(

            BookingEntity booking, TourEntity tour, User agent, User customer) {

        String tourImageUrl = null;

        String name = null;

        String destination = null;

        String tourType = null;

        Double rating = null;

        TourDetailsInBookingDTO tourDetails = null;

        String freeCancelation = null;



        if (tour != null) {

            tourImageUrl = tour.getImageUrls().isEmpty() ? null : tour.getImageUrls().get(0);

            name = tour.getName();

            destination = tour.getDestination();

            tourType = tour.getTourType();

            rating = tour.getRating();

            freeCancelation = computeFreeCancelationDeadline(booking.getDate(), tour);

        }

        tourDetails = tour != null
                ? buildTourDetails(booking, tour)
                : buildTourDetailsWithoutTour(booking);



        List<String> documentUrls = booking.getDocumentUrls() != null

                ? List.copyOf(booking.getDocumentUrls())

                : List.of();



        return new BookingDetailResponseDTO(

                booking.getId(),

                booking.getTourId(),

                booking.getState(),

                tourImageUrl,

                name,

                destination,

                tourDetails,

                buildTravelAgent(agent),

                buildCustomerDetails(booking, customer),

                documentUrls,

                freeCancelation,

                tourType,

                rating,

                booking.getCanceledBy(),

                booking.getCancelReason(),

                buildPendingChangeRequest(booking));

    }



    public PendingChangeRequestDTO buildPendingChangeRequest(BookingEntity booking) {

        if (!"PENDING".equals(booking.getPendingChangeStatus())) {

            return null;

        }

        String dateDisplay = booking.getPendingChangeDate() != null

                ? formatDisplayDate(booking.getPendingChangeDate())

                        + (booking.getPendingChangeDuration() != null

                                ? " (" + booking.getPendingChangeDuration() + ")"

                                : "")

                : null;

        String mealDisplay = booking.getPendingChangeMealPlan() != null

                ? MEAL_CODE_TO_DISPLAY.getOrDefault(

                        booking.getPendingChangeMealPlan(), booking.getPendingChangeMealPlan())

                : null;

        int adults = booking.getPendingChangeAdultCount() != null

                ? booking.getPendingChangeAdultCount()

                : booking.getAdultCount();

        int children = booking.getPendingChangeChildrenCount() != null

                ? booking.getPendingChangeChildrenCount()

                : booking.getChildrenCount();

        BookingEntity guestSource = new BookingEntity();

        guestSource.setAdultCount(adults);

        guestSource.setChildrenCount(children);

        return new PendingChangeRequestDTO(

                "PENDING",

                dateDisplay,

                booking.getPendingChangeDuration(),

                mealDisplay,

                buildGuestsLabel(guestSource),

                booking.getPendingChangeDate());

    }



    private String computeFreeCancelationDeadline(String tourStartIso, TourEntity tour) {

        if (tourStartIso == null || tour == null) {

            return null;

        }

        try {

            return LocalDate.parse(tourStartIso, ISO)

                    .minusDays(tour.getFreeCancelationDaysBefore())

                    .format(FREE_CANCEL_DISPLAY);

        } catch (DateTimeParseException e) {

            return null;

        }

    }



    private String computeTotalPrice(TourEntity tour, String duration, int adults) {

        String priceStr = tour.getPrice().get(duration);

        if (priceStr == null) {

            return "N/A";

        }

        try {

            int perPerson = Integer.parseInt(priceStr.replace("$", "").replace(",", "").trim());

            return "$" + (perPerson * adults);

        } catch (NumberFormatException e) {

            return priceStr;

        }

    }

}


