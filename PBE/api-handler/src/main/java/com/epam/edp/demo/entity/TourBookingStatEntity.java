package com.epam.edp.demo.entity;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "tour_booking_stats")
public class TourBookingStatEntity {

    @Id
    private String id;
    private String bookingId;
    private String tourId;
    private String travelAgentId;
    private int adultCount;
    private int childrenCount;
    private String state;
    @Indexed
    private Instant capturedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getTourId() { return tourId; }
    public void setTourId(String tourId) { this.tourId = tourId; }

    public String getTravelAgentId() { return travelAgentId; }
    public void setTravelAgentId(String travelAgentId) { this.travelAgentId = travelAgentId; }

    public int getAdultCount() { return adultCount; }
    public void setAdultCount(int adultCount) { this.adultCount = adultCount; }

    public int getChildrenCount() { return childrenCount; }
    public void setChildrenCount(int childrenCount) { this.childrenCount = childrenCount; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public Instant getCapturedAt() { return capturedAt; }
    public void setCapturedAt(Instant capturedAt) { this.capturedAt = capturedAt; }
}
