package org.example.Abstraction.AbstractClass;

public abstract class Shape {

    String color;


    public Shape(String color){
        this.color = color;
    }

    // Abstract method:- no body, MUST be implemented by subclasses
    public abstract  double area();
    public abstract  double perimeter();

    // Concrete Method: has implementation, inherited as-is
    public  void displayColor(){
        System.out.println("Color: "+ color);
    }

    public void describe(){
        System.out.printf("Area: %.2f | Perimeter: %.2f%n", area(), perimeter());
    }
}

// Shape s = new Shape("Red") // COMPLIER ERROR - cannot instantiate abstract class!

class Circle extends Shape{
    double radius;

    public Circle(String color, double radius){
        super(color);
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
    @Override
    public  double perimeter(){
        return 2 * Math.PI * radius;
    }
}

class Rectangle extends Shape{
    double width, height;

    public Rectangle(String color, double width, double height){
        super(color);
        this.width = width; this.height = height;
    }

    @Override
    public double area() {
        return  width * height;
    }

    @Override
    public double perimeter() {
        return 2 * (width + height);
    }
}

class Main{
    public static void main(String[]args){
        Shape c = new Circle("Red", 7);
        Shape r = new Rectangle("Blue", 5, 3);

        c.displayColor();
        c.describe();

        r.displayColor();
        r.describe();
    }
}