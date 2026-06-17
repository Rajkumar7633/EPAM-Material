package com.epam.edp.demo.dto.tour;

public class GuestQuantityDTO {
    private int adultsMaxValue;
    private int childrenMaxValue;
    private int totalMaxValue;

    public GuestQuantityDTO(int adultsMaxValue, int childrenMaxValue, int totalMaxValue) {
        this.adultsMaxValue = adultsMaxValue;
        this.childrenMaxValue = childrenMaxValue;
        this.totalMaxValue = totalMaxValue;
    }

    public int getAdultsMaxValue() { return adultsMaxValue; }
    public void setAdultsMaxValue(int adultsMaxValue) { this.adultsMaxValue = adultsMaxValue; }
    public int getChildrenMaxValue() { return childrenMaxValue; }
    public void setChildrenMaxValue(int childrenMaxValue) { this.childrenMaxValue = childrenMaxValue; }
    public int getTotalMaxValue() { return totalMaxValue; }
    public void setTotalMaxValue(int totalMaxValue) { this.totalMaxValue = totalMaxValue; }
}
