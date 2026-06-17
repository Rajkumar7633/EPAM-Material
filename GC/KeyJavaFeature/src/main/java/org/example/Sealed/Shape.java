package org.example.Sealed;

public sealed  class  Shape permits Circle, Rectangle, Triangle {
}

final class Circle extends Shape{
    private final double radius;

    public Circle(double radius){
        this.radius = radius;
    }
    public double radius(){
        return  radius;
    }
}
final class Rectangle extends Shape{

    private final double width, height;

    public Rectangle(double w, double h){
        this.width = w;
        this.height = h;
    }

    public double width(){
        return width;
    }
    public  double height(){
        return  height;
    }
}
non-sealed class  Triangle extends Shape{
 ///  non -sealed:  anyone can extends Triangle
}

