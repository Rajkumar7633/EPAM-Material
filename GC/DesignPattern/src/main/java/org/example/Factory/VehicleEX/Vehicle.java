package org.example.Factory.VehicleEX;

public interface Vehicle {
    void drive();
}

// concrete Products

// Car
class Car implements Vehicle{

    @Override
    public void drive(){
        System.out.println("Driving Car");
    }
}
// Bike
class  Bike implements Vehicle{
    @Override
    public void drive() {
        System.out.println("Driving Bike");
    }
}
//Factory
class VehicleFactory{
    public static Vehicle getVehicle(String type){
        if(type.equalsIgnoreCase("CAR")){
            return new Car();
        }
        if(type.equalsIgnoreCase("BIKE")){
            return new Bike();
        }
        throw new IllegalArgumentException("Invalid Vehicle");
    }
}

class Main{
    static void main() {
        Vehicle vehicle1 = VehicleFactory.getVehicle("CAR");
        vehicle1.drive();

        Vehicle vehicle2 = VehicleFactory.getVehicle("BIKE");
        vehicle2.drive();
    }
}




