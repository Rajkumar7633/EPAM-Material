package org.example.Strategy.UberPricing;

import org.example.Strategy.PaymentStrategy.PaymentStrategy;

interface PricingStrategy {
    double calculateFare(double distance);
}

class NormalPricing implements PricingStrategy{
    @Override
    public double calculateFare(double distance){
        return distance * 10;
    }
}

class PeakPricing implements PricingStrategy{
    public double calculateFare(double distance){
        return  distance * 30;
    }
}

class FestivalPricing implements PricingStrategy{
    @Override
    public double calculateFare(double distance) {
        return distance * 50;
    }
}

class cabService{
    private PricingStrategy strategy;

    public cabService(PricingStrategy strategy){
        this.strategy=strategy;
    }

    public void getFare(double distance){
        double fare = strategy.calculateFare(distance);
        System.out.println("Fare: "+ fare);
    }
}

class Main{

    static void main(String[]args) {

        cabService normal = new cabService(new NormalPricing());
        normal.getFare(10);
        cabService peak = new cabService(new PeakPricing());
        normal.getFare(20);
        cabService festival = new cabService(new FestivalPricing());
        normal.getFare(30);
    }
}
