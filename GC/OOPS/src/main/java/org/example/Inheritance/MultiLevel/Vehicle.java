package org.example.Inheritance.MultiLevel;


// Grandparent
public class Vehicle {
    public void start() {
        System.out.println("Vehicle started.");
    }
}

// PArent
class Car extends Vehicle{
    public void honk(){
        System.out.println("Car honks");
    }
}
// Child
class ElectricCar extends Car{
    public void charge(){
        System.out.println("Charging battery........");
    }
}
/// Electric intherits: start() from Vehicle, honk() from car, + its own charge()
///
class Main{
    static void main(String[]args) {
        ElectricCar tesla = new ElectricCar();
        tesla.start();
        tesla.honk();
        tesla.charge();
    }
}
