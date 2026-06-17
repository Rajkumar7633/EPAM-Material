package org.example.Inheritance.IsARelationShip;

public class Animal {

    String name;
    int age;

    public void eat(){
        System.out.println(name + " is eating");
    }

    public void breathe(){
        System.out.println(name+ " is breathing");
    }

    public void sleep(){
        System.out.println(name+ " is sleeping");
    }
}

// CHILD CLASS (subclass) - inherits Animal's eat, breathe, sleep
