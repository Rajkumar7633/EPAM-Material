package com.epam.edp.demo.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.epam.edp.demo.domain.CancellationReason;
import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.event.BookingStateChangeEvent;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.booking.ChangeRequestResponseDTO;
import com.epam.edp.demo.dto.booking.ConfirmBookingResponseDTO;
import com.epam.edp.demo.dto.booking.CreateChangeRequestDTO;
import com.epam.edp.demo.dto.booking.BookedTourDTO;
import com.epam.edp.demo.dto.booking.BookedTourListResponseDTO;
import com.epam.edp.demo.dto.booking.BookingDetailResponseDTO;
import com.epam.edp.demo.dto.booking.CancelBookingRequestDTO;
import com.epam.edp.demo.dto.booking.CancelBookingResponseDTO;
import com.epam.edp.demo.dto.booking.CreateBookingRequestDetailsDTO;
import com.epam.edp.demo.dto.booking.CreateBookingResponseDetailsDTO;
import com.epam.edp.demo.dto.booking.DocumentUploadResponseDTO;
import com.epam.edp.demo.dto.booking.DocumentViewDTO;
import com.epam.edp.demo.dto.booking.PersonalDetailDTO;
import com.epam.edp.demo.dto.booking.UpdateBookingRequestDTO;
import com.epam.edp.demo.dto.booking.UpdateBookingResponseDTO;
import com.epam.edp.demo.entity.BookingEntity;
import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.exception.TourFullyBookedException;
import com.epam.edp.demo.mapper.BookingMapper;
import com.epam.edp.demo.repository.BookingRepository;
import com.epam.edp.demo.repository.TourRepository;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.security.InjectionGuard;
import com.epam.edp.demo.service.BookingService;
import com.epam.edp.demo.service.S3DocumentService;

@Service
public class BookingServiceImpl implements BookingService {

    private static final String STATE_BOOKED = "BOOKED";
    private static final String STATE_CONFIRMED = "CONFIRMED";
    private static final String STATE_STARTED = "STARTED";
    private static final String STATE_FINISHED = "FINISHED";
    private static final String STATE_CANCELED = "CANCELED";

    private static final String CANCELED_BY_CUSTOMER = "CUSTOMER";
    private static final String CANCELED_BY_AGENT = "TRAVEL AGENT";

    private static final String BOOKING_NOT_FOUND = "Booking not found: ";
    private static final String ACCESS_DENIED_MSG = "Access denied to this booking";

    private static final int FREE_CANCELLATION_THRESHOLD_DAYS = 10;
    private static final String PENDING_CHANGE_STATUS = "PENDING";
    private static final String CONFIRMATION_MODE_OFFLINE = "OFFLINE";
    private static final String OFFLINE_CHANNEL_PHONE = "PHONE";
    private static final String OFFLINE_CHANNEL_IN_PERSON = "IN_PERSON";

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DISPLAY_MONTH =
            DateTimeFormatter.ofPattern("MMMM d, yyyy");
    private static final Map<String, String> MEAL_CODE_TO_DISPLAY = Map.of(
            "BB", "Breakfast (BB)",
            "HB", "Half-board (HB)",
            "FB", "Full-board (FB)",
            "AI", "All inclusive (AI)"
    );

    private final BookingRepository bookingRepository;
    private final TourRepository tourRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final S3DocumentService s3DocumentService;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            TourRepository tourRepository,
            UserRepository userRepository,
            BookingMapper bookingMapper,
            ApplicationEventPublisher eventPublisher,
            S3DocumentService s3DocumentService) {
        this.bookingRepository = bookingRepository;
        this.tourRepository = tourRepository;
        this.userRepository = userRepository;
        this.bookingMapper = bookingMapper;
        this.eventPublisher = eventPublisher;
        this.s3DocumentService = s3DocumentService;
    }

    @Override
    public CreateBookingResponseDetailsDTO createBooking(
            CreateBookingRequestDetailsDTO request) {

        TourEntity tour = tourRepository.findById(request.getTourId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tour not found: " + request.getTourId()));

        validateBookingRequest(request, tour);

        User agent = userRepository.findByRole(Role.TRAVEL_AGENT)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No travel agent available"));

        BookingEntity booking = new BookingEntity();
        booking.setId(UUID.randomUUID().toString());
        booking.setUserId(request.getUserId());
        userRepository.findById(request.getUserId())
                .ifPresent(user -> booking.setContactEmail(user.getEmail()));
        booking.setTourId(request.getTourId());
        booking.setTravelAgentId(agent.getId());
        booking.setState(STATE_BOOKED);
        booking.setDate(request.getDate());
        booking.setDuration(request.getDuration());
        booking.setMealPlan(request.getMealPlan());
        booking.setAdultCount(request.getGuests().getAdult());
        booking.setChildrenCount(request.getGuests().getChildren());

        if (request.getPersonalDetails() != null) {
            booking.setPersonalDetails(
                    mapPersonalDetails(request.getPersonalDetails()));
        }

        bookingRepository.save(booking);
        eventPublisher.publishEvent(new BookingStateChangeEvent(this, booking, null));

        String freeCancelation = computeFreeCancelation(
                request.getDate(), tour.getFreeCancelationDaysBefore());
        String details = buildConfirmationMessage(request, tour);

        return new CreateBookingResponseDetailsDTO(freeCancelation, details);
    }

    @Override
    public BookingDetailResponseDTO getBookingById(
            String bookingId, String currentUserId) {

        BookingEntity booking = findBookingOrThrow(bookingId);
        verifyAccess(booking, currentUserId);

        TourEntity tour = tourRepository.findById(booking.getTourId())
                .orElse(null);
        User agent = findAssignedAgent(booking);
        User customer = findCustomer(booking);
        backfillContactEmailIfMissing(booking, customer);

        return bookingMapper.toBookingDetailResponse(booking, tour, agent, customer);
    }

    private void backfillContactEmailIfMissing(BookingEntity booking, User customer) {
        if ((booking.getContactEmail() == null || booking.getContactEmail().isBlank())
                && customer != null
                && customer.getEmail() != null
                && !customer.getEmail().isBlank()) {
            booking.setContactEmail(customer.getEmail());
            bookingRepository.save(booking);
        }
    }

    @Override
    public ConfirmBookingResponseDTO confirmBooking(String bookingId, String agentId) {
        BookingEntity booking = findBookingOrThrow(bookingId);
        verifyAssignedAgent(booking, agentId);

        if (!STATE_BOOKED.equals(booking.getState())) {
            throw new IllegalStateException(
                    "Only bookings in BOOKED state can be confirmed");
        }

        int docCount = booking.getDocumentCount();
        if (docCount <= 0
                && (booking.getDocumentUrls() == null
                        || booking.getDocumentUrls().isEmpty())) {
            throw new IllegalStateException(
                    "Cannot confirm booking without uploaded customer documents");
        }

        String previousState = booking.getState();
        booking.setState(STATE_CONFIRMED);
        bookingRepository.save(booking);
        eventPublisher.publishEvent(
                new BookingStateChangeEvent(this, booking, previousState));

        TourEntity tour = tourRepository.findById(booking.getTourId()).orElse(null);
        User agent = findAssignedAgent(booking);
        User customer = findCustomer(booking);
        backfillContactEmailIfMissing(booking, customer);
        BookingDetailResponseDTO detail =
                bookingMapper.toBookingDetailResponse(booking, tour, agent, customer);

        return new ConfirmBookingResponseDTO(
                "Booking confirmed successfully", detail);
    }

    @Override
    public CancelBookingResponseDTO cancelBooking(
            String bookingId,
            String currentUserId,
            CancelBookingRequestDTO request) {

        BookingEntity booking = findBookingOrThrow(bookingId);

        String state = booking.getState();
        if (STATE_CANCELED.equals(state)
                || STATE_STARTED.equals(state)
                || STATE_FINISHED.equals(state)) {
            throw new IllegalStateException(
                    "Cannot cancel a booking in state: " + state);
        }

        boolean isOwner = verifyAccess(booking, currentUserId);

        boolean feeApplied = isCancellationFeeApplicable(booking);
        String previousState = booking.getState();

        String cancelReason = resolveCancelReason(request, isOwner);
        booking.setState(STATE_CANCELED);
        booking.setCanceledBy(isOwner ? CANCELED_BY_CUSTOMER : CANCELED_BY_AGENT);
        booking.setCancelReason(cancelReason);
        bookingRepository.save(booking);
        eventPublisher.publishEvent(new BookingStateChangeEvent(this, booking, previousState));

        String message = feeApplied
                ? "Booking canceled successfully. A cancellation fee applies as it is "
                    + "less than 10 days before the tour start date."
                : "Booking canceled successfully. No cancellation fee applied.";

        return new CancelBookingResponseDTO(message, feeApplied);
    }

    @Override
    public UpdateBookingResponseDTO updateBooking(
            String bookingId,
            String currentUserId,
            UpdateBookingRequestDTO request) {

        BookingEntity booking = findBookingOrThrow(bookingId);
        verifyAssignedAgent(booking, currentUserId);

        if (!STATE_BOOKED.equals(booking.getState())) {
            throw new IllegalStateException(
                    "Bookings can only be edited while in BOOKED state. "
                            + "After confirmation, only cancellation is allowed.");
        }

        if (hasPendingChangeRequest(booking)) {
            throw new IllegalStateException(
                    "A pending change request must be resolved before applying offline updates");
        }

        validateOfflineConfirmation(request);

        TourEntity tour = tourRepository.findById(booking.getTourId())
                .orElseThrow(() -> new ResourceNotFoundException("Tour not found"));

        validateUpdateRequest(request, tour);
        applyUpdates(booking, request);
        bookingRepository.save(booking);

        User agent = findAssignedAgent(booking);
        User customer = findCustomer(booking);
        BookingDetailResponseDTO detail =
                bookingMapper.toBookingDetailResponse(booking, tour, agent, customer);

        return new UpdateBookingResponseDTO(
                "Booking updated successfully after offline customer confirmation", detail);
    }

    @Override
    public ChangeRequestResponseDTO createChangeRequest(
            String bookingId,
            String agentId,
            CreateChangeRequestDTO request) {

        BookingEntity booking = findBookingOrThrow(bookingId);
        verifyAssignedAgent(booking, agentId);

        if (!STATE_BOOKED.equals(booking.getState())) {
            throw new IllegalStateException(
                    "Change requests can only be created for bookings in BOOKED state");
        }

        if (hasPendingChangeRequest(booking)) {
            throw new IllegalStateException(
                    "A change request is already pending customer approval");
        }

        TourEntity tour = tourRepository.findById(booking.getTourId())
                .orElseThrow(() -> new ResourceNotFoundException("Tour not found"));

        UpdateBookingRequestDTO validationPayload = new UpdateBookingRequestDTO(
                request.date(),
                request.duration(),
                request.mealPlan(),
                request.guests(),
                null,
                null,
                null,
                null);
        validateUpdateRequest(validationPayload, tour);
        assertHasProposedChanges(booking, request);

        storePendingChangeRequest(booking, request);
        bookingRepository.save(booking);

        return buildChangeRequestResponse(
                booking,
                tour,
                "Change request sent to customer for approval");
    }

    @Override
    public ChangeRequestResponseDTO approveChangeRequest(
            String bookingId,
            String customerId) {

        BookingEntity booking = findBookingOrThrow(bookingId);
        if (!customerId.equals(booking.getUserId())) {
            throw new AccessDeniedException(
                    "Only the customer can approve a booking change request");
        }

        if (!hasPendingChangeRequest(booking)) {
            throw new IllegalStateException("No pending change request for this booking");
        }

        TourEntity tour = tourRepository.findById(booking.getTourId())
                .orElseThrow(() -> new ResourceNotFoundException("Tour not found"));

        applyPendingChangeRequest(booking);
        clearPendingChangeRequest(booking);
        bookingRepository.save(booking);

        return buildChangeRequestResponse(
                booking,
                tour,
                "Change request approved and booking updated");
    }

    @Override
    public ChangeRequestResponseDTO rejectChangeRequest(
            String bookingId,
            String customerId) {

        BookingEntity booking = findBookingOrThrow(bookingId);
        if (!customerId.equals(booking.getUserId())) {
            throw new AccessDeniedException(
                    "Only the customer can reject a booking change request");
        }

        if (!hasPendingChangeRequest(booking)) {
            throw new IllegalStateException("No pending change request for this booking");
        }

        TourEntity tour = tourRepository.findById(booking.getTourId())
                .orElseThrow(() -> new ResourceNotFoundException("Tour not found"));

        clearPendingChangeRequest(booking);
        bookingRepository.save(booking);

        return buildChangeRequestResponse(
                booking,
                tour,
                "Change request rejected");
    }

    @Override
    public DocumentUploadResponseDTO uploadDocuments(
            String bookingId,
            String currentUserId,
            List<String> documentUrls) {

        BookingEntity booking = findBookingOrThrow(bookingId);
        boolean isOwner = verifyAccess(booking, currentUserId);
        if (!isOwner) {
            throw new AccessDeniedException(
                    "Only the customer can upload documents for this booking");
        }

        if (!STATE_BOOKED.equals(booking.getState())) {
            throw new IllegalStateException(
                    "Documents can only be uploaded when booking is in BOOKED state");
        }

        List<String> existing = booking.getDocumentUrls() != null
                ? new ArrayList<>(booking.getDocumentUrls())
                : new ArrayList<>();
        existing.addAll(documentUrls);
        
        booking.setDocumentUrls(existing);
        booking.setDocumentCount(existing.size());

        bookingRepository.save(booking);

        return new DocumentUploadResponseDTO(
                "Documents uploaded successfully", existing.size(), existing);
    }

    @Override
    public DocumentUploadResponseDTO uploadMultipartDocuments(
            String bookingId,
            String currentUserId,
            java.util.List<org.springframework.web.multipart.MultipartFile> files) {

        BookingEntity booking = findBookingOrThrow(bookingId);
        verifyAccess(booking, currentUserId);

        if (!STATE_BOOKED.equals(booking.getState())) {
            throw new IllegalStateException(
                    "Documents can only be uploaded when booking is in BOOKED state");
        }

        // Validate ALL files before uploading any
        for (org.springframework.web.multipart.MultipartFile file : files) {
            s3DocumentService.validateFile(file);
        }

        // Upload to S3 and collect URLs
        List<String> uploadedUrls = new ArrayList<>();
        for (org.springframework.web.multipart.MultipartFile file : files) {
            try {
                String url = s3DocumentService.uploadFile(file, bookingId, currentUserId);
                uploadedUrls.add(url);
            } catch (java.io.IOException e) {
                throw new RuntimeException(
                        "Failed to upload file: " + file.getOriginalFilename(), e);
            }
        }

        // Replace (not append) existing document URLs
        booking.setDocumentUrls(uploadedUrls);
        booking.setDocumentCount(uploadedUrls.size());
        bookingRepository.save(booking);

        return new DocumentUploadResponseDTO(
                "Documents uploaded to S3 successfully", uploadedUrls.size(), uploadedUrls);
    }

    @Override
    public List<String> getDocumentUrls(String bookingId, String currentUserId) {
        BookingEntity booking = findBookingOrThrow(bookingId);
        verifyAccess(booking, currentUserId);
        return booking.getDocumentUrls() != null ? booking.getDocumentUrls() : List.of();
    }

    @Override
    public List<DocumentViewDTO> getPresignedDocumentUrls(String bookingId, String currentUserId) {
        BookingEntity booking = findBookingOrThrow(bookingId);
        verifyAccess(booking, currentUserId);
        List<String> stored = booking.getDocumentUrls();
        if (stored == null || stored.isEmpty()) return List.of();
        return stored.stream().map(key -> {
            String presignedUrl = s3DocumentService.generatePresignedUrl(key);
            String filename = key.contains("/") ? key.substring(key.lastIndexOf('/') + 1) : key;
            return new DocumentViewDTO(key, presignedUrl, filename);
        }).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public DocumentUploadResponseDTO deleteAllDocuments(String bookingId, String currentUserId) {
        BookingEntity booking = findBookingOrThrow(bookingId);
        verifyAccess(booking, currentUserId);
        // Delete each object from S3
        List<String> existing = booking.getDocumentUrls();
        if (existing != null) {
            existing.forEach(s3DocumentService::deleteObject);
        }
        booking.setDocumentUrls(new ArrayList<>());
        booking.setDocumentCount(0);
        bookingRepository.save(booking);
        return new DocumentUploadResponseDTO("All documents deleted", 0, List.of());
    }

    @Override
    public DocumentUploadResponseDTO deleteSingleDocument(String bookingId, String currentUserId, String key) {
        BookingEntity booking = findBookingOrThrow(bookingId);
        verifyAccess(booking, currentUserId);

        List<String> existing = booking.getDocumentUrls() != null
                ? new ArrayList<>(booking.getDocumentUrls())
                : new ArrayList<>();

        if (existing.remove(key)) {
            s3DocumentService.deleteObject(key);
        }

        booking.setDocumentUrls(existing);
        booking.setDocumentCount(existing.size());
        bookingRepository.save(booking);

        return new DocumentUploadResponseDTO(
                "Document deleted", existing.size(), existing);
    }

    @Override
    public BookedTourListResponseDTO getBookingsByUser(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId query parameter is required");
        }
        InjectionGuard.assertSafe(userId, "userId");
        List<BookedTourDTO> dtos = bookingRepository.findByUserId(userId)
                .stream()
                .map(booking -> {
                    TourEntity tour = tourRepository.findById(booking.getTourId())
                            .orElse(null);
                    User agent = findAssignedAgent(booking);
                    User customer = findCustomer(booking);
                    return bookingMapper.toBookedTourDto(booking, tour, agent, customer);
                })
                .filter(dto -> dto.getName() != null)
                .toList();

        return new BookedTourListResponseDTO(dtos);
    }

    @Override
    public BookedTourListResponseDTO getBookingsByAgent(String agentId) {
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Agent not found: " + agentId));

        List<BookedTourDTO> dtos = bookingRepository.findByTravelAgentId(agentId)
                .stream()
                .map(booking -> {
                    TourEntity tour = tourRepository.findById(booking.getTourId())
                            .orElse(null);
                    User customer = findCustomer(booking);
                    return bookingMapper.toBookedTourDto(booking, tour, agent, customer);
                })
                .filter(dto -> dto.getName() != null)
                .toList();

        return new BookedTourListResponseDTO(dtos);
    }

    private User findCustomer(BookingEntity booking) {
        if (booking.getUserId() == null) {
            return null;
        }
        return userRepository.findById(booking.getUserId()).orElse(null);
    }

    private void verifyAssignedAgent(BookingEntity booking, String agentId) {
        if (!agentId.equals(booking.getTravelAgentId())) {
            throw new AccessDeniedException(
                    "Only the assigned travel agent can perform this action");
        }
    }

    private String resolveCancelReason(CancelBookingRequestDTO request, boolean isOwner) {
        if (request == null || request.getReason() == null || request.getReason().isBlank()) {
            if (!isOwner) {
                throw new IllegalArgumentException(
                        "Cancellation reason is required when a travel agent cancels a tour");
            }
            return null;
        }
        return CancellationReason.resolveDisplayLabel(request.getReason());
    }

    private void validateOfflineConfirmation(UpdateBookingRequestDTO request) {
        if (!CONFIRMATION_MODE_OFFLINE.equalsIgnoreCase(request.confirmationMode())) {
            throw new IllegalArgumentException(
                    "Customer confirmation is required. Use confirmationMode OFFLINE with "
                            + "customerConfirmedOffline=true, or submit a change request.");
        }
        if (!Boolean.TRUE.equals(request.customerConfirmedOffline())) {
            throw new IllegalArgumentException(
                    "You must confirm that the customer agreed to these changes offline");
        }
        String channel = request.offlineChannel();
        if (channel == null
                || (!OFFLINE_CHANNEL_PHONE.equalsIgnoreCase(channel)
                        && !OFFLINE_CHANNEL_IN_PERSON.equalsIgnoreCase(channel))) {
            throw new IllegalArgumentException(
                    "offlineChannel must be PHONE or IN_PERSON");
        }
    }

    private boolean hasPendingChangeRequest(BookingEntity booking) {
        return PENDING_CHANGE_STATUS.equals(booking.getPendingChangeStatus());
    }

    private void storePendingChangeRequest(
            BookingEntity booking,
            CreateChangeRequestDTO request) {

        booking.setPendingChangeStatus(PENDING_CHANGE_STATUS);
        booking.setPendingChangeDate(
                request.date() != null ? request.date() : booking.getDate());
        booking.setPendingChangeDuration(
                request.duration() != null ? request.duration() : booking.getDuration());
        booking.setPendingChangeMealPlan(
                request.mealPlan() != null ? request.mealPlan() : booking.getMealPlan());
        if (request.guests() != null) {
            booking.setPendingChangeAdultCount(request.guests().getAdult());
            booking.setPendingChangeChildrenCount(request.guests().getChildren());
        } else {
            booking.setPendingChangeAdultCount(booking.getAdultCount());
            booking.setPendingChangeChildrenCount(booking.getChildrenCount());
        }
    }

    private void applyPendingChangeRequest(BookingEntity booking) {
        if (booking.getPendingChangeDate() != null) {
            booking.setDate(booking.getPendingChangeDate());
        }
        if (booking.getPendingChangeDuration() != null) {
            booking.setDuration(booking.getPendingChangeDuration());
        }
        if (booking.getPendingChangeMealPlan() != null) {
            booking.setMealPlan(booking.getPendingChangeMealPlan());
        }
        if (booking.getPendingChangeAdultCount() != null) {
            booking.setAdultCount(booking.getPendingChangeAdultCount());
        }
        if (booking.getPendingChangeChildrenCount() != null) {
            booking.setChildrenCount(booking.getPendingChangeChildrenCount());
        }
    }

    private void clearPendingChangeRequest(BookingEntity booking) {
        booking.setPendingChangeStatus(null);
        booking.setPendingChangeDate(null);
        booking.setPendingChangeDuration(null);
        booking.setPendingChangeMealPlan(null);
        booking.setPendingChangeAdultCount(null);
        booking.setPendingChangeChildrenCount(null);
    }

    private void assertHasProposedChanges(
            BookingEntity booking,
            CreateChangeRequestDTO request) {

        if (!hasAnyProposedChange(booking, request)) {
            throw new IllegalArgumentException(
                    "At least one booking field must differ from the current values");
        }
    }

    private boolean hasAnyProposedChange(BookingEntity booking, CreateChangeRequestDTO request) {
        if (request.date() != null && !request.date().equals(booking.getDate())) {
            return true;
        }
        if (request.duration() != null && !request.duration().equals(booking.getDuration())) {
            return true;
        }
        if (request.mealPlan() != null && !request.mealPlan().equals(booking.getMealPlan())) {
            return true;
        }
        return request.guests() != null
                && (request.guests().getAdult() != booking.getAdultCount()
                    || request.guests().getChildren() != booking.getChildrenCount());
    }

    private ChangeRequestResponseDTO buildChangeRequestResponse(
            BookingEntity booking,
            TourEntity tour,
            String message) {

        User agent = findAssignedAgent(booking);
        User customer = findCustomer(booking);
        BookingDetailResponseDTO detail =
                bookingMapper.toBookingDetailResponse(booking, tour, agent, customer);
        return new ChangeRequestResponseDTO(message, detail);
    }

    private void validateUpdateRequest(UpdateBookingRequestDTO request, TourEntity tour) {
        if (request.duration() != null && !tour.getDurations().contains(request.duration())) {
            throw new IllegalArgumentException(
                    "Duration '" + request.duration() + "' is not available for this tour");
        }
        if (request.mealPlan() != null) {
            String mealCode = "(" + request.mealPlan().toUpperCase() + ")";
            boolean mealValid = tour.getMealPlans().stream()
                    .anyMatch(mp -> mp.contains(mealCode));
            if (!mealValid) {
                throw new IllegalArgumentException(
                        "Meal plan '" + request.mealPlan() + "' is not available for this tour");
            }
        }
        if (request.guests() != null) {
            int adults = request.guests().getAdult();
            int children = request.guests().getChildren();
            if (adults > tour.getAdultsMaxValue()
                    || children > tour.getChildrenMaxValue()
                    || (adults + children) > tour.getTotalMaxValue()) {
                throw new IllegalArgumentException("Guest count exceeds tour capacity");
            }
        }
    }

    private BookingEntity findBookingOrThrow(String bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        BOOKING_NOT_FOUND + bookingId));
    }

    /**
     * Verifies that the current user is either the booking owner or
     * the assigned travel agent. The currentUserId is the UUID from
     * the security principal.
     *
     * @return true if the user is the owner, false if the assigned agent.
     */
    private boolean verifyAccess(BookingEntity booking, String currentUserId) {
        boolean isOwner = currentUserId.equals(booking.getUserId());
        boolean isAssignedAgent = currentUserId.equals(
                booking.getTravelAgentId());

        if (!isOwner && !isAssignedAgent) {
            throw new AccessDeniedException(ACCESS_DENIED_MSG);
        }
        return isOwner;
    }

    private User findAssignedAgent(BookingEntity booking) {
        if (booking.getTravelAgentId() == null) {
            return null;
        }
        return userRepository.findById(booking.getTravelAgentId()).orElse(null);
    }

    private boolean isCancellationFeeApplicable(BookingEntity booking) {
        try {
            LocalDate tourStart = LocalDate.parse(booking.getDate(), ISO);
            long daysUntilStart = ChronoUnit.DAYS.between(
                    LocalDate.now(), tourStart);
            return daysUntilStart < FREE_CANCELLATION_THRESHOLD_DAYS;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private void applyUpdates(BookingEntity booking, UpdateBookingRequestDTO request) {
        if (request.date() != null) {
            booking.setDate(request.date());
        }
        if (request.duration() != null) {
            booking.setDuration(request.duration());
        }
        if (request.mealPlan() != null) {
            booking.setMealPlan(request.mealPlan());
        }
        if (request.guests() != null) {
            booking.setAdultCount(request.guests().getAdult());
            booking.setChildrenCount(request.guests().getChildren());
        }
        if (request.personalDetails() != null) {
            booking.setPersonalDetails(
                    mapPersonalDetails(request.personalDetails()));
        }
    }

    private List<Map<String, String>> mapPersonalDetails(
            List<PersonalDetailDTO> personalDetails) {

        return personalDetails.stream()
                .map(pd -> {
                    Map<String, String> m = new HashMap<>();
                    m.put("firstName", pd.getFirstName());
                    m.put("lastName", pd.getLastName());
                    return m;
                })
                .toList();
    }

    private void validateBookingRequest(
            CreateBookingRequestDetailsDTO req, TourEntity tour) {

        if (!tour.getDurations().contains(req.getDuration())) {
            throw new IllegalArgumentException(
                    "Duration '" + req.getDuration()
                            + "' is not available for this tour");
        }

        String mealCode = "(" + req.getMealPlan().toUpperCase() + ")";
        boolean mealValid = tour.getMealPlans().stream()
                .anyMatch(mp -> mp.contains(mealCode));
        if (!mealValid) {
            throw new IllegalArgumentException(
                    "Meal plan '" + req.getMealPlan()
                            + "' is not available for this tour");
        }

        int adults = req.getGuests().getAdult();
        int children = req.getGuests().getChildren();
        if (adults > tour.getAdultsMaxValue()
                || children > tour.getChildrenMaxValue()
                || (adults + children) > tour.getTotalMaxValue()) {
            throw new IllegalArgumentException(
                    "Guest count exceeds tour capacity");
        }

        int activeBookedGuests = countActiveGuests(req.getTourId());
        int requestedGuests = adults + children;

        if (activeBookedGuests + requestedGuests > tour.getTotalMaxValue()) {
            throw new TourFullyBookedException(
                    "Tour is fully booked. No available capacity.");
        }
    }

    private int countActiveGuests(String tourId) {
        return bookingRepository.findByTourIdAndState(tourId, STATE_BOOKED)
                    .stream()
                    .mapToInt(b -> b.getAdultCount() + b.getChildrenCount())
                    .sum()
                + bookingRepository.findByTourIdAndState(tourId, STATE_CONFIRMED)
                    .stream()
                    .mapToInt(b -> b.getAdultCount() + b.getChildrenCount())
                    .sum()
                + bookingRepository.findByTourIdAndState(tourId, STATE_STARTED)
                    .stream()
                    .mapToInt(b -> b.getAdultCount() + b.getChildrenCount())
                    .sum();
    }

    private String computeFreeCancelation(String date, int daysBefore) {
        try {
            return LocalDate.parse(date, ISO)
                    .minusDays(daysBefore)
                    .format(ISO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String buildConfirmationMessage(
            CreateBookingRequestDetailsDTO req, TourEntity tour) {

        String locationName = tour.getHotelName() != null
                ? tour.getHotelName()
                : tour.getName();

        String dateDisplay;

        try {
            dateDisplay = LocalDate.parse(req.getDate(), ISO)
                    .format(DISPLAY_MONTH);
        } catch (DateTimeParseException e) {
            dateDisplay = req.getDate();
        }

        String mealDisplay = MEAL_CODE_TO_DISPLAY.getOrDefault(
                req.getMealPlan(), req.getMealPlan());
        int adults = req.getGuests().getAdult();

        String adultLabel =
                adults == 1 ? "1 adult" : adults + " adults";

        return String.format(
                "You have booked at %s, starting date %s (%s), %s for %s "
                        + "successfully. Please upload your travel documents to "
                        + "the booking on the 'My Tours' page and wait for the "
                        + "Travel Agent to contact you.",
                locationName, dateDisplay, req.getDuration(),
                mealDisplay, adultLabel);
    }
}