package org.example.Simple;

public class Car {

    String brand;
    String color;
    int speed;


    // METHOD:-  behaviour: What a car can DO
    public void accelerate(int increase){
        speed = speed +increase;
        System.out.println(brand + " accelerated to "+ speed + " km/h");
    }

    public void brake(){
        speed = 0;
        System.out.println(brand+ " stopped.");
    }
    public void displayInfo(){
        System.out.println("Brand: "+ brand + "| Color: "+ color + "| Speed: "+ speed);
    }
}

class Main{
    static void main(String[]args) {
        Car car1 = new Car();
        car1.brand = "Toyota";
        car1.color = "Red";
        car1.speed = 0;


        // Creating Object 2 - Completely Independent!

        Car car2 = new Car();
        car2.brand = "BMW";
        car2.color = "Black";
        car2.speed =0;

        car1.accelerate(60);
        car2.accelerate(120);

        car1.displayInfo();
        car2.displayInfo();
    }
}