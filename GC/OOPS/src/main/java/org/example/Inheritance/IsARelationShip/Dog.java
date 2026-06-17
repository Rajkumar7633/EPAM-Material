package org.example.Inheritance.IsARelationShip;

public class Dog extends Animal {
    String breed;

    // Dog -specifies method - not in Animal

    public void bark(){
        System.out.println(name + " says : Woof!  Woof!");
    }

    // Overriding eat() - Dog has a specific way of eating

    @Override
    public void eat(){
        System.out.println(name+ " eats dog feed eagerly. ");
    }
}

class Main{
    static void main(String[]args) {
        Dog d = new Dog();
        d.name = "Bruno";
        d.breed = "Labrador";


        d.breathe();   // Inherited: Bruno is breathing
        d.eat();   //// Overridden: Bruno eats dog food eagerly.
        d.bark(); // Dog-specific: Bruno says: Woof! Woof!
    }
}
