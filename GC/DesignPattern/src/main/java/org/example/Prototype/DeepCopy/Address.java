package org.example.Prototype.DeepCopy;

public class Address implements Cloneable{
    String city;
    Address(String city){
        this.city = city;
    }
    @Override
    protected Object clone() throws CloneNotSupportedException{
        return super.clone();
    }
}

class Student implements Cloneable{
    String name;
    Address address;
    Student(String name, Address address){
        this.name = name;
        this.address = address;
    }
    @Override
    protected Object clone() throws CloneNotSupportedException {
        Student student = (Student) super.clone();
        student.address = (Address) address.clone();
        return student;
    }
}
class Main{
    static void main()throws Exception {
        Address addr = new Address("Delhi");
        Student s1 = new Student("Raj", addr);
        Student s2 = (Student) s1.clone();
        s2.address.city = "Mumbai";
        System.out.println(s1.address.city);
        System.out.println(s2.address.city);
    }
}