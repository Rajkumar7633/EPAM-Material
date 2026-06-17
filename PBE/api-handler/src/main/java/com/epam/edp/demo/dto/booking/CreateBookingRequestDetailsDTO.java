package com.epam.edp.demo.dto.booking;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class CreateBookingRequestDetailsDTO {
    @NotBlank private String userId;
    @NotBlank private String tourId;
    @NotBlank private String date;
    @NotBlank private String duration;
    @NotBlank private String mealPlan;
    @NotNull  private GuestsDTO guests;
    @NotNull  private List<PersonalDetailDTO> personalDetails;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getTourId() { return tourId; }
    public void setTourId(String tourId) { this.tourId = tourId; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
    public String getMealPlan() { return mealPlan; }
    public void setMealPlan(String mealPlan) { this.mealPlan = mealPlan; }
    public GuestsDTO getGuests() { return guests; }
    public void setGuests(GuestsDTO guests) { this.guests = guests; }
    public List<PersonalDetailDTO> getPersonalDetails() { return personalDetails == null ? null : new ArrayList<>(personalDetails); }
    public void setPersonalDetails(List<PersonalDetailDTO> personalDetails) { this.personalDetails = personalDetails == null ? null : new ArrayList<>(personalDetails); }
}
