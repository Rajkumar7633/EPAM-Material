package org.example.Prototype;

public class Employee implements Cloneable {

    private String name;
    private String department;

    public Employee(String name, String department){
        this.name= name;
        this.department = department;
    }

    @Override
    protected Object clone() throws CloneNotSupportedException{

        return super.clone();
    }
    public void display(){
        System.out.println(name + " " + department);
    }

}

class Main{
    static void main()throws Exception {
        Employee emp1 = new Employee("Raj", "IT");
        Employee emp2 = (Employee) emp1.clone();
        emp1.display();
        emp2.display();
        System.out.println(emp1 == emp2);
    }
}
