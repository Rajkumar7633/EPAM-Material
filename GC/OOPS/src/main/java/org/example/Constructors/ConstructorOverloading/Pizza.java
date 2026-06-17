package org.example.Constructors.ConstructorOverloading;

public class Pizza {
    String size;

    String crust;
    String topping;

    public Pizza(String size){
        this.size =size;
    }
    public Pizza(String size, String crust){
        this.size = size;
        this.crust = crust;
        this.topping = "Margherita";
    }

    public Pizza(String size, String crust, String topping){
        this.size = size;
        this.crust = crust;
        this.topping = topping;

    }

    public void describe(){
        System.out.println(size+ " | " + crust + " Crust | " + topping);
    }
}

class Order{
    public static void main(String[]args){
        Pizza p1 = new Pizza("Small");
        Pizza p2 = new Pizza("Medium", "Stuffed");
        Pizza p3 = new Pizza("Large", "Pan" , "BBQ Chicken");

        p1.describe();
        p2.describe();
        p3.describe();
    }
}
