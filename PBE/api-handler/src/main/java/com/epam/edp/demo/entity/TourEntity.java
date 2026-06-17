package com.epam.edp.demo.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Document(collection = "tours")
public class TourEntity {
    @Id
    private String id;
    private String name;
    private String destination;
    private String tourType;
    private double rating;
    private int reviewCount;
    private List<String> startDates;
    private List<String> durations;
    /** Display names, e.g. "Breakfast (BB)", "All inclusive (AI)" */
    private List<String> mealPlans;
    /** Duration label -> price string, e.g. "7 days" -> "$1400" */
    private Map<String, String> price;
    private int freeCancelationDaysBefore;
    private List<String> imageUrls;
    private String summary;
    private String accommodation;
    private String hotelName;
    private String hotelDescription;
    private Map<String, String> customDetails;
    private int adultsMaxValue;
    private int childrenMaxValue;
    private int totalMaxValue;
    private Map<String, String> mealSupplementsPerDay;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getTourType() { return tourType; }
    public void setTourType(String tourType) { this.tourType = tourType; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
    public List<String> getStartDates() { return startDates == null ? null : new ArrayList<>(startDates); }
    public void setStartDates(List<String> startDates) { this.startDates = startDates == null ? null : new ArrayList<>(startDates); }
    public List<String> getDurations() { return durations == null ? null : new ArrayList<>(durations); }
    public void setDurations(List<String> durations) { this.durations = durations == null ? null : new ArrayList<>(durations); }
    public List<String> getMealPlans() { return mealPlans == null ? null : new ArrayList<>(mealPlans); }
    public void setMealPlans(List<String> mealPlans) { this.mealPlans = mealPlans == null ? null : new ArrayList<>(mealPlans); }
    public Map<String, String> getPrice() { return price == null ? null : new HashMap<>(price); }
    public void setPrice(Map<String, String> price) { this.price = price == null ? null : new HashMap<>(price); }
    public int getFreeCancelationDaysBefore() { return freeCancelationDaysBefore; }
    public void setFreeCancelationDaysBefore(int freeCancelationDaysBefore) { this.freeCancelationDaysBefore = freeCancelationDaysBefore; }
    public List<String> getImageUrls() { return imageUrls == null ? null : new ArrayList<>(imageUrls); }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls == null ? null : new ArrayList<>(imageUrls); }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getAccommodation() { return accommodation; }
    public void setAccommodation(String accommodation) { this.accommodation = accommodation; }
    public String getHotelName() { return hotelName; }
    public void setHotelName(String hotelName) { this.hotelName = hotelName; }
    public String getHotelDescription() { return hotelDescription; }
    public void setHotelDescription(String hotelDescription) { this.hotelDescription = hotelDescription; }
    public Map<String, String> getCustomDetails() { return customDetails == null ? null : new HashMap<>(customDetails); }
    public void setCustomDetails(Map<String, String> customDetails) { this.customDetails = customDetails == null ? null : new HashMap<>(customDetails); }
    public int getAdultsMaxValue() { return adultsMaxValue; }
    public void setAdultsMaxValue(int adultsMaxValue) { this.adultsMaxValue = adultsMaxValue; }
    public int getChildrenMaxValue() { return childrenMaxValue; }
    public void setChildrenMaxValue(int childrenMaxValue) { this.childrenMaxValue = childrenMaxValue; }
    public int getTotalMaxValue() { return totalMaxValue; }
    public void setTotalMaxValue(int totalMaxValue) { this.totalMaxValue = totalMaxValue; }
    public Map<String, String> getMealSupplementsPerDay() { return mealSupplementsPerDay == null ? null : new HashMap<>(mealSupplementsPerDay); }
    public void setMealSupplementsPerDay(Map<String, String> mealSupplementsPerDay) { this.mealSupplementsPerDay = mealSupplementsPerDay == null ? null : new HashMap<>(mealSupplementsPerDay); }
}
