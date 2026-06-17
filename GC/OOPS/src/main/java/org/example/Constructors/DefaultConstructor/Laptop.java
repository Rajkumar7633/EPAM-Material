package org.example.Constructors.DefaultConstructor;

public class Laptop {

    String brand;
    int ram;
    String os;

    public Laptop(){
        brand = "Apple";
        ram = 8;
        os = "MAC";
        System.out.println("Laptop object created with default values! ");
    }
}

class Main{
    static void main(String[]args) {
        Laptop l1 = new Laptop();          // Triggers the constructors automatically
        // Output:  Laptop object created with default values!
        System.out.println(l1.brand+ " | " + l1.ram + "GB | "+ l1.os);
    }
}
