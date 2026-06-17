package org.example.Constructors.ParameterizedConstructor;

public class Laptop {
    String brand;
    int ram;
    String os;

    public Laptop(String brand,int ram, String os){
        this.brand = brand;
        this.ram = ram;
        this.os = os;
    }
}

class  Main {
    static void main(String[]args) {


        Laptop l1 = new Laptop("Dell", 16, "Ubuntu");
        Laptop apple = new Laptop("Macbook", 32, "macOS");

        System.out.println(l1.brand+ " " + l1.ram + "GB");
        System.out.println(apple.ram+ " " + apple.ram+ "GB");
    }
}

