package org.example.Factory.FactoryMethod;

interface Shape{
    void draw();
}

class Rectangle implements Shape{
    public void draw() {
        System.out.println("Draw Rectangle");
    }
}
class Circle implements Shape{
    public void draw(){
        System.out.println("Draw Cricle");
    }
}
abstract class ShapeFactory{
    abstract Shape createShape();
}

class CircleFactory extends ShapeFactory{
    Shape createShape(){
        return new Circle();
    }
}

class RectangleFactory extends ShapeFactory{
    Shape createShape(){
        return  new Rectangle();
    }
}
public class Main {

    static void main() {


        ShapeFactory factory = new CircleFactory();
        Shape shape1 = factory.createShape();
        shape1.draw();

        ShapeFactory factory1 = new RectangleFactory();
        Shape shape2 = factory1.createShape();
        shape2.draw();
    }
}

