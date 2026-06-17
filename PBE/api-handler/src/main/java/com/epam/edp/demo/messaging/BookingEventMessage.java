package com.epam.edp.demo.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingEventMessage {

    private String bookingId;
    private String tourId;
    private String tourName;
    private String country;
    private String resort;
    private String travelAgentId;
    private String agentName;
    private String agentEmail;
    private int adultCount;
    private int childrenCount;
    private int totalClients;
    private double tourRating;
    private String bookingState;
    private String previousState;
    private String bookingDate;
    private String capturedAt;

    public BookingEventMessage() {
        // Required for JSON deserialization
    }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getTourId() { return tourId; }
    public void setTourId(String tourId) { this.tourId = tourId; }

    public String getTourName() { return tourName; }
    public void setTourName(String tourName) { this.tourName = tourName; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getResort() { return resort; }
    public void setResort(String resort) { this.resort = resort; }

    public String getTravelAgentId() { return travelAgentId; }
    public void setTravelAgentId(String travelAgentId) { this.travelAgentId = travelAgentId; }

    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }

    public String getAgentEmail() { return agentEmail; }
    public void setAgentEmail(String agentEmail) { this.agentEmail = agentEmail; }

    public int getAdultCount() { return adultCount; }
    public void setAdultCount(int adultCount) { this.adultCount = adultCount; }

    public int getChildrenCount() { return childrenCount; }
    public void setChildrenCount(int childrenCount) { this.childrenCount = childrenCount; }

    public int getTotalClients() { return totalClients; }
    public void setTotalClients(int totalClients) { this.totalClients = totalClients; }

    public double getTourRating() { return tourRating; }
    public void setTourRating(double tourRating) { this.tourRating = tourRating; }

    public String getBookingState() { return bookingState; }
    public void setBookingState(String bookingState) { this.bookingState = bookingState; }

    public String getPreviousState() { return previousState; }
    public void setPreviousState(String previousState) { this.previousState = previousState; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public String getCapturedAt() { return capturedAt; }
    public void setCapturedAt(String capturedAt) { this.capturedAt = capturedAt; }
}
