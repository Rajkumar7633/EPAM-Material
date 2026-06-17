package com.myapp.service;

import com.myapp.model.UserType;

public class DiscountService {

    /**
     * Applies a discount based on the user type.
     * STANDARD = 0% off, PREMIUM = 20% off, VIP = 40% off
     */
    public double apply(UserType userType, double price) {
        return switch (userType) {
            case PREMIUM -> price * 0.80;
            case VIP     -> price * 0.60;
            default      -> price;
        };
    }
}

