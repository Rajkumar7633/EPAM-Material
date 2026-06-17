package org.example.Decorator;

interface Pizza{
    String getDescription();
    int cost();
}

// Base
class PlainPizza implements  Pizza{
    public String getDescription(){
        return "Plain pizza";
    }
    public  int cost() {
        return 100;
    }
}

// Decorator(wrapper)
abstract class PizzaDecorator implements Pizza{
    protected Pizza pizza;
    public PizzaDecorator(Pizza pizza){
        this.pizza = pizza;
    }
    public String getDescription() {
        return pizza.getDescription();
    }
    public int cost(){
        return pizza.cost();
    }
}

// Concrete Decorators eg cheese

class CheeseDecorator extends PizzaDecorator{
    public CheeseDecorator(Pizza pizza){
        super(pizza);
    }

    public String getDescription(){
        return pizza.getDescription()+ ", cheese";
    }
    public int cost(){
        return pizza.cost() + 30;
    }
}
class OliveDecorator extends PizzaDecorator {

    public OliveDecorator(Pizza pizza) {
        super(pizza);
    }

    public String getDescription() {
        return pizza.getDescription() + ", Olives";
    }

    public int cost() {
        return pizza.cost() + 20;
    }
}

public class Main {
    public static void main(String[] args) {

        Pizza pizza = new PlainPizza();

        pizza = new CheeseDecorator(pizza);  // add cheese
        pizza = new OliveDecorator(pizza);   // add olives

        System.out.println(pizza.getDescription());
        System.out.println("Cost: " + pizza.cost());
    }
}