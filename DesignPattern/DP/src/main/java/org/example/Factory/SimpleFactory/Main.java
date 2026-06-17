package org.example.Factory.SimpleFactory;


//📌 Idea
//
//One class decides which object to create using if-else / switch
//
//👉 Centralized object creation

interface Shape{
    void draw();
}

class Circle implements Shape{
    public void draw() {
        System.out.println("Drawing Cricle");
    }
}
class  Rectangle implements  Shape{

    public void draw() {
        System.out.println("Drawing Rectangle");
    }
}

// Factory Class


class ShapeFactory{
    public static Shape getShape(String type){
        if(type.equalsIgnoreCase("CIRCLE")){
            return  new Circle();
        } else if (type.equalsIgnoreCase("RECTANGLE")) {
            return new Rectangle();
        }
        throw new IllegalArgumentException("Invalid shape type");
    }
}

public class Main {

    public static void main(String []args) {
        Shape shape1 = ShapeFactory.getShape("CIRCLE");
        shape1.draw();

        Shape shape2 = ShapeFactory.getShape("RECTANGLE");
        shape2.draw();
    }
}
