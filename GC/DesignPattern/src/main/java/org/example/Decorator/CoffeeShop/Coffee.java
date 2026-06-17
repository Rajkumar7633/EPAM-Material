package org.example.Decorator.CoffeeShop;

// Components

interface Coffee {
    String getDescription();
    double cost();
}

// Concrete Components
class SimpleCoffee implements Coffee{

    @Override
    public String getDescription(){
        return "Simple Coffee";
    }

    @Override
    public double cost(){
        return 100;
    }
}

// Decorator Base class
abstract class CoffeeDecorator implements Coffee
{
    protected Coffee coffee;

    public CoffeeDecorator(Coffee coffee){
        this.coffee= coffee;
    }
}

// Steps 4 : Milk Decorator

class MilkDecorator extends CoffeeDecorator{
    public  MilkDecorator(Coffee coffee){
        super(coffee);
    }

    @Override
    public String getDescription(){
        return coffee.getDescription() + ", Milk";
    }

    @Override
    public double cost(){
        return coffee.cost() + 20;
    }
}

// Sugar Decorator
class SugarDecorator extends  CoffeeDecorator{
    public SugarDecorator(Coffee coffee){
        super(coffee);
    }

    @Override
    public String getDescription() {
        return coffee.getDescription()+", Sugar";
    }

    @Override
    public double cost() {
        return coffee.cost() + 10;
    }
}

// Cream Decorator

class CreamDecorator extends  CoffeeDecorator
{
    public CreamDecorator(Coffee coffee){
        super(coffee);
    }

    @Override
    public String getDescription() {
        return coffee.getDescription()+ ", Cream";
    }

    @Override
    public double cost() {
        return coffee.cost() + 30;
    }
}

// Main Class
class DecoratorDemo{
    static void main(String[]args) {
        Coffee coffee = new SimpleCoffee();

        coffee = new MilkDecorator(coffee);
        coffee = new SugarDecorator(coffee);
        coffee = new CreamDecorator(coffee);

        System.out.println(coffee.getDescription());
        System.out.println(coffee.cost());
    }
}