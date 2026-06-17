package com.epam.edp.demo.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "bookings")
public class BookingEntity {
    @Id
    private String id;
    @Indexed
    private String userId;
    private String contactEmail;
    @Indexed
    private String tourId;
    @Indexed
    private String travelAgentId;
    @Indexed
    private String state;
    private String date;
    private String duration;
    private String mealPlan;
    private int adultCount;
    private int childrenCount;
    private List<Map<String, String>> personalDetails;
    private String canceledBy;
    private String cancelReason;
    private int documentCount;
    private List<String> documentUrls;
    private String createdAt;
    private String pendingChangeStatus;
    private String pendingChangeDate;
    private String pendingChangeDuration;
    private String pendingChangeMealPlan;
    private Integer pendingChangeAdultCount;
    private Integer pendingChangeChildrenCount;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getTourId() { return tourId; }
    public void setTourId(String tourId) { this.tourId = tourId; }
    public String getTravelAgentId() { return travelAgentId; }
    public void setTravelAgentId(String travelAgentId) { this.travelAgentId = travelAgentId; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
    public String getMealPlan() { return mealPlan; }
    public void setMealPlan(String mealPlan) { this.mealPlan = mealPlan; }
    public int getAdultCount() { return adultCount; }
    public void setAdultCount(int adultCount) { this.adultCount = adultCount; }
    public int getChildrenCount() { return childrenCount; }
    public void setChildrenCount(int childrenCount) { this.childrenCount = childrenCount; }
    public List<Map<String, String>> getPersonalDetails() { return personalDetails == null ? null : new ArrayList<>(personalDetails); }
    public void setPersonalDetails(List<Map<String, String>> personalDetails) { this.personalDetails = personalDetails == null ? null : new ArrayList<>(personalDetails); }
    public String getCanceledBy() { return canceledBy; }
    public void setCanceledBy(String canceledBy) { this.canceledBy = canceledBy; }
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
    public int getDocumentCount() { return documentCount; }
    public void setDocumentCount(int documentCount) { this.documentCount = documentCount; }
    public List<String> getDocumentUrls() { return documentUrls == null ? null : new ArrayList<>(documentUrls); }
    public void setDocumentUrls(List<String> documentUrls) { this.documentUrls = documentUrls == null ? null : new ArrayList<>(documentUrls); }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getPendingChangeStatus() { return pendingChangeStatus; }
    public void setPendingChangeStatus(String pendingChangeStatus) { this.pendingChangeStatus = pendingChangeStatus; }
    public String getPendingChangeDate() { return pendingChangeDate; }
    public void setPendingChangeDate(String pendingChangeDate) { this.pendingChangeDate = pendingChangeDate; }
    public String getPendingChangeDuration() { return pendingChangeDuration; }
    public void setPendingChangeDuration(String pendingChangeDuration) { this.pendingChangeDuration = pendingChangeDuration; }
    public String getPendingChangeMealPlan() { return pendingChangeMealPlan; }
    public void setPendingChangeMealPlan(String pendingChangeMealPlan) { this.pendingChangeMealPlan = pendingChangeMealPlan; }
    public Integer getPendingChangeAdultCount() { return pendingChangeAdultCount; }
    public void setPendingChangeAdultCount(Integer pendingChangeAdultCount) { this.pendingChangeAdultCount = pendingChangeAdultCount; }
    public Integer getPendingChangeChildrenCount() { return pendingChangeChildrenCount; }
    public void setPendingChangeChildrenCount(Integer pendingChangeChildrenCount) { this.pendingChangeChildrenCount = pendingChangeChildrenCount; }
}
