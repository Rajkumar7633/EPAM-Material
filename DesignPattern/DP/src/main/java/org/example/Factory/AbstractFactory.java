package org.example.Factory;

//📌 Definition
//
//Provides an interface to create families of related objects without specifying their concrete classes.
//
//👉 Simple:
//
//Factory creates multiple related products
//Not just one object (like Factory Method)
//🍔 Real-World Idea
//
//👉 Think:
//
//McDonald's Menu
//Burger King Menu
//
//Each has:
//
//Burger
//Fries
//
//➡️ These are families of products

//🎯 Goal
//
//Create:
//
//Veg Burger / Chicken Burger
//Veg Fries / Chicken Fries
//
//From:
//
//McDonald's Factory
//Burger King Factory

interface Burger{
    void prepare();
}
interface  Fires{
    void serve();
}

class McVegBurger implements Burger{
    public void prepare(){
        System.out.println("Preparring McDonlad's Veg Berger");
    }
}

class  McChickenBurger implements  Burger{
    public void prepare() {
        System.out.println("Preparing McDonlad's Chicken Burger");
    }
}

class  McFries implements Fires{
    public void serve(){
        System.out.println("Serving McDonald's Fries");
    }
}

class BKVegBurger implements  Burger{
    public void prepare(){
        System.out.println("Preparing BurgerKing Veg Berger");
    }
}
class  BKChickenBurger implements  Burger{
    public void prepare(){
        System.out.println("Preparing BurgerKing ChickenBurger");
    }
}
class  BKFries implements Fires{
    public void serve(){
        System.out.println("Serving BurgerKing fries");
    }
}
interface ResturantFactory{
    Burger createBurger(String type);
    Fires createFries();
}

// Concret Factories
class McDonaldsFactory implements ResturantFactory{
    public Burger createBurger(String type){
        if(type.equalsIgnoreCase("VEG")){
            return new McVegBurger();
        }
        else{
            return new McChickenBurger();
        }
    }
    public Fires createFries(){
        return  new McFries();
    }
}

class BKFactory implements ResturantFactory{
    public Burger createBurger(String type){
        if(type.equalsIgnoreCase("VEG")){
            return new BKVegBurger();
        }
        else{
            return  new BKChickenBurger();
        }
    }

    public Fires createFries() {
        return new BKFries();
    }
}


public class AbstractFactory {

    static void main(String[] args) {
        ResturantFactory factory = new McDonaldsFactory();
        Burger burger = factory.createBurger("VEG");
        Fires fires = factory.createFries();
        burger.prepare();
        fires.serve();

        System.out.println("-------------Switching Brand---------------");

        factory  = new BKFactory();
        burger = factory.createBurger("VEG");
        fires = factory.createFries();
        burger.prepare();
        fires.serve();



    }

}
