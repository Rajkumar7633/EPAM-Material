package com.epam.edp.demo.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "reviews")
public class ReviewEntity {
    @Id
    private String id;
    private String bookingId;
    private String tourId;
    private String authorUserId;
    private String authorName;
    private String authorImageUrl;
    private String createdAt;
    private String updatedAt;
    private int rate;
    private String reviewContent;
    private boolean flaggedForModeration;
    private String status = "Published";
    private String moderationStatus;
    private String moderationReason;
    private String moderatedAt;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getTourId() { return tourId; }
    public void setTourId(String tourId) { this.tourId = tourId; }
    public String getAuthorUserId() { return authorUserId; }
    public void setAuthorUserId(String authorUserId) { this.authorUserId = authorUserId; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public String getAuthorImageUrl() { return authorImageUrl; }
    public void setAuthorImageUrl(String authorImageUrl) { this.authorImageUrl = authorImageUrl; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    public int getRate() { return rate; }
    public void setRate(int rate) { this.rate = rate; }
    public String getReviewContent() { return reviewContent; }
    public void setReviewContent(String reviewContent) { this.reviewContent = reviewContent; }
    public boolean isFlaggedForModeration() { return flaggedForModeration; }
    public void setFlaggedForModeration(boolean flaggedForModeration) { this.flaggedForModeration = flaggedForModeration; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getModerationStatus() { return moderationStatus; }
    public void setModerationStatus(String moderationStatus) { this.moderationStatus = moderationStatus; }
    public String getModerationReason() { return moderationReason; }
    public void setModerationReason(String moderationReason) { this.moderationReason = moderationReason; }
    public String getModeratedAt() { return moderatedAt; }
    public void setModeratedAt(String moderatedAt) { this.moderatedAt = moderatedAt; }
}
