package com.epam.edp.demo.dto.tour;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TourDetailsDTO {
    private String id;
    private String name;
    private String destination;
    private double rating;
    private List<String> imageUrls;
    private String summary;
    private int freeCancelationDaysBefore;
    private List<String> durations;
    /** Field name matches spec (intentional typo preserved) */
    private String accomodiation;
    private String hotelName;
    private String hotelDescription;
    private List<String> mealPlans;
    private Map<String, String> customDetails;
    private List<String> startDates;
    private GuestQuantityDTO guestQuantity;
    private Map<String, String> price;
    private Map<String, String> mealSupplementsPerDay;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public List<String> getImageUrls() { return imageUrls == null ? null : new ArrayList<>(imageUrls); }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls == null ? null : new ArrayList<>(imageUrls); }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public int getFreeCancelationDaysBefore() { return freeCancelationDaysBefore; }
    public void setFreeCancelationDaysBefore(int freeCancelationDaysBefore) { this.freeCancelationDaysBefore = freeCancelationDaysBefore; }
    public List<String> getDurations() { return durations == null ? null : new ArrayList<>(durations); }
    public void setDurations(List<String> durations) { this.durations = durations == null ? null : new ArrayList<>(durations); }
    public String getAccomodiation() { return accomodiation; }
    public void setAccomodiation(String accomodiation) { this.accomodiation = accomodiation; }
    public String getHotelName() { return hotelName; }
    public void setHotelName(String hotelName) { this.hotelName = hotelName; }
    public String getHotelDescription() { return hotelDescription; }
    public void setHotelDescription(String hotelDescription) { this.hotelDescription = hotelDescription; }
    public List<String> getMealPlans() { return mealPlans == null ? null : new ArrayList<>(mealPlans); }
    public void setMealPlans(List<String> mealPlans) { this.mealPlans = mealPlans == null ? null : new ArrayList<>(mealPlans); }
    public Map<String, String> getCustomDetails() { return customDetails == null ? null : new HashMap<>(customDetails); }
    public void setCustomDetails(Map<String, String> customDetails) { this.customDetails = customDetails == null ? null : new HashMap<>(customDetails); }
    public List<String> getStartDates() { return startDates == null ? null : new ArrayList<>(startDates); }
    public void setStartDates(List<String> startDates) { this.startDates = startDates == null ? null : new ArrayList<>(startDates); }
    public GuestQuantityDTO getGuestQuantity() { return guestQuantity; }
    public void setGuestQuantity(GuestQuantityDTO guestQuantity) { this.guestQuantity = guestQuantity; }
    public Map<String, String> getPrice() { return price == null ? null : new HashMap<>(price); }
    public void setPrice(Map<String, String> price) { this.price = price == null ? null : new HashMap<>(price); }
    public Map<String, String> getMealSupplementsPerDay() { return mealSupplementsPerDay == null ? null : new HashMap<>(mealSupplementsPerDay); }
    public void setMealSupplementsPerDay(Map<String, String> mealSupplementsPerDay) { this.mealSupplementsPerDay = mealSupplementsPerDay == null ? null : new HashMap<>(mealSupplementsPerDay); }
}
