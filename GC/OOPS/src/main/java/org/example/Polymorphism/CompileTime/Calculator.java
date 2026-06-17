package org.example.Polymorphism.CompileTime;

public class Calculator {

    // Same method name 'add' - 3 different paramters lists
    public int add(int a, int b){
        System.out.println("Adding two int");
        return a + b;
    }

    public double add(double a, double b){
        System.out.println("Adding two double");
        return  a + b;
    }

    public int add(int a ,int b, int c){
        System.out.println("Adding three  ints");
        return a + b + c;
    }

    public String add(String a , String b){
        System.out.println("Concatenating string");
        return a + b;
    }
}


class Main{
    static void main(String[]args) {

        Calculator calc = new Calculator();
        System.out.println(calc.add(5,10));
        System.out.println(calc.add(3.14, 2.71));
        System.out.println(calc.add(1,2,3));
        System.out.println(calc.add("Hello", "OOP"));
    }
}