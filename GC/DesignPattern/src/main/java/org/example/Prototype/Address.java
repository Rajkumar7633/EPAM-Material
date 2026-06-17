package org.example.Prototype;


// Shallow Copy
//Copies only top-level object.
//
//References remain shared.
//
//Student
//   |
// Address
//
//Address object is shared.

//Output
//Mumbai
//
//Why?
//
//Because both objects point to same Address.
//
//s1 --------> Address
//
//s2 --------> Address
//
//Shared reference.

class Address {

    String city;

    public Address(String city){
        this.city = city;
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
    protected Object clone() throws CloneNotSupportedException{
        return super.clone();
    }

}

class Main1{
    static void main() throws Exception {
        Address addr = new Address("Delhi");
        Student s1 = new Student("Raj", addr);
        Student s2 = (Student) s1.clone();
        s2.address.city = "Mumbai";
        System.out.println(s1.address.city);
    }
}