package com.epam.edp.demo.dto.booking;

import java.util.ArrayList;
import java.util.List;

public class BookedTourDTO {
    private String id;
    private String tourId;
    private String state;
    private String tourImageUrl;
    private String name;
    private String destination;
    private TourDetailsInBookingDTO tourDetails;
    private TravelAgentDTO travelAgent;
    private CustomerDetailsDTO customerDetails;
    private String freeCancelation;
    private String tourType;
    private String canceledBy;
    private String cancelReason;
    /** All passengers: each entry has "firstName" and "lastName" */
    private List<PassengerDTO> passengers;
    /** S3 keys/URLs of all uploaded documents for this booking */
    private List<String> documentUrls;
    /** Count of uploaded documents */
    private int documentCount;
    private PendingChangeRequestDTO pendingChangeRequest;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTourId() { return tourId; }
    public void setTourId(String tourId) { this.tourId = tourId; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getTourImageUrl() { return tourImageUrl; }
    public void setTourImageUrl(String tourImageUrl) { this.tourImageUrl = tourImageUrl; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public TourDetailsInBookingDTO getTourDetails() { return tourDetails; }
    public void setTourDetails(TourDetailsInBookingDTO tourDetails) { this.tourDetails = tourDetails; }
    public TravelAgentDTO getTravelAgent() { return travelAgent; }
    public void setTravelAgent(TravelAgentDTO travelAgent) { this.travelAgent = travelAgent; }
    public CustomerDetailsDTO getCustomerDetails() { return customerDetails; }
    public void setCustomerDetails(CustomerDetailsDTO customerDetails) { this.customerDetails = customerDetails; }
    public String getFreeCancelation() { return freeCancelation; }
    public void setFreeCancelation(String freeCancelation) { this.freeCancelation = freeCancelation; }
    public String getTourType() { return tourType; }
    public void setTourType(String tourType) { this.tourType = tourType; }
    public String getCanceledBy() { return canceledBy; }
    public void setCanceledBy(String canceledBy) { this.canceledBy = canceledBy; }
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
    public List<PassengerDTO> getPassengers() { return passengers == null ? null : new ArrayList<>(passengers); }
    public void setPassengers(List<PassengerDTO> passengers) { this.passengers = passengers == null ? null : new ArrayList<>(passengers); }
    public List<String> getDocumentUrls() { return documentUrls == null ? null : new ArrayList<>(documentUrls); }
    public void setDocumentUrls(List<String> documentUrls) { this.documentUrls = documentUrls == null ? null : new ArrayList<>(documentUrls); }
    public int getDocumentCount() { return documentCount; }
    public void setDocumentCount(int documentCount) { this.documentCount = documentCount; }
    public PendingChangeRequestDTO getPendingChangeRequest() { return pendingChangeRequest; }
    public void setPendingChangeRequest(PendingChangeRequestDTO pendingChangeRequest) { this.pendingChangeRequest = pendingChangeRequest; }
}
