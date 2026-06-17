package org.example.Constructors.ConstructorChaining;

public class Employee {

    String name;
    String department;
    double salary;

    public Employee(String name){
        this(name, "General", 30000); // calls the 3 arg constructor
    }

    public Employee(String name,String department){
        this(name, department, 50000); // calls the 3 args constructor
    }

    public Employee(String name, String department, double salary){
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    public void print(){
        System.out.println(name + " | " + department + " | $" + salary);
    }

    @Override
    public String toString() {
        return "Employee{name='" + name + "', department='" + department + "', salary=" + salary + "}";
    }
}

class Main{
    static void main(String[]args) {
        Employee e1 = new Employee("Alice");
        Employee e2 = new Employee("Bob", "Engineering");
        Employee e3 = new Employee("Eve", "Finance", 7000);
        System.out.println(e1);
        System.out.println(e2);
        System.out.println(e3);
    }
}
