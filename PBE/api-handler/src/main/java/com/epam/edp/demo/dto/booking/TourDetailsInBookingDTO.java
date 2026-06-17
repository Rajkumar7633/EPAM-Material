package com.epam.edp.demo.dto.booking;

public class TourDetailsInBookingDTO {
    private String date;
    private String mealPlan;
    private String guests;
    private String totalPrice;
    private String documents;
    private String tourStartDateIso;
    private Integer freeCancelationDaysBefore;
    private String startDateDisplay;
    private String duration;

    public TourDetailsInBookingDTO(
            String date,
            String mealPlan,
            String guests,
            String totalPrice,
            String documents) {
        this(date, mealPlan, guests, totalPrice, documents, null, null, null, null);
    }

    public TourDetailsInBookingDTO(
            String date,
            String mealPlan,
            String guests,
            String totalPrice,
            String documents,
            String tourStartDateIso,
            Integer freeCancelationDaysBefore,
            String startDateDisplay,
            String duration) {
        this.date = date;
        this.mealPlan = mealPlan;
        this.guests = guests;
        this.totalPrice = totalPrice;
        this.documents = documents;
        this.tourStartDateIso = tourStartDateIso;
        this.freeCancelationDaysBefore = freeCancelationDaysBefore;
        this.startDateDisplay = startDateDisplay;
        this.duration = duration;
    }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getMealPlan() { return mealPlan; }
    public void setMealPlan(String mealPlan) { this.mealPlan = mealPlan; }
    public String getGuests() { return guests; }
    public void setGuests(String guests) { this.guests = guests; }
    public String getTotalPrice() { return totalPrice; }
    public void setTotalPrice(String totalPrice) { this.totalPrice = totalPrice; }
    public String getDocuments() { return documents; }
    public void setDocuments(String documents) { this.documents = documents; }
    public String getTourStartDateIso() { return tourStartDateIso; }
    public void setTourStartDateIso(String tourStartDateIso) { this.tourStartDateIso = tourStartDateIso; }
    public Integer getFreeCancelationDaysBefore() { return freeCancelationDaysBefore; }
    public void setFreeCancelationDaysBefore(Integer freeCancelationDaysBefore) {
        this.freeCancelationDaysBefore = freeCancelationDaysBefore;
    }
    public String getStartDateDisplay() { return startDateDisplay; }
    public void setStartDateDisplay(String startDateDisplay) { this.startDateDisplay = startDateDisplay; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
}
