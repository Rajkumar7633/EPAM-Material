package com.epam.edp.demo.dto.tour;

import java.util.ArrayList;
import java.util.List;

public class TourSummaryDTO {
    private String id;
    private String name;
    private String destination;
    private String startDate;
    private List<String> durations;
    private List<String> mealPlans;
    private String price;
    private double rating;
    private int reviews;
    private String freeCancelation;
    private String imageUrl;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public List<String> getDurations() { return durations == null ? null : new ArrayList<>(durations); }
    public void setDurations(List<String> durations) { this.durations = durations == null ? null : new ArrayList<>(durations); }
    public List<String> getMealPlans() { return mealPlans == null ? null : new ArrayList<>(mealPlans); }
    public void setMealPlans(List<String> mealPlans) { this.mealPlans = mealPlans == null ? null : new ArrayList<>(mealPlans); }
    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public int getReviews() { return reviews; }
    public void setReviews(int reviews) { this.reviews = reviews; }
    public String getFreeCancelation() { return freeCancelation; }
    public void setFreeCancelation(String freeCancelation) { this.freeCancelation = freeCancelation; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
