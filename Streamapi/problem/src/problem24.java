//Q24) Given a list of employees, find the employee with the lowest salary.

import java.util.*;
import java.util.stream.Collectors;

public class problem24 {

    static  class Employee{
        private String name;
        private double salary;

        Employee(String name, double salary){
            this.name = name;
            this.salary =salary;
        }

        public double getSalary() {
            return salary;
        }

        public String getName() {
            return name;
        }
    }

    public static void main(String[] args) {
        List<Employee> list = Arrays.asList(
                new Employee("Raj", 50000),
                new Employee("Vipul", 45000)
        );

        Optional<Employee> co = list.stream().min(Comparator.comparing(Employee::getSalary));

        co.ifPresent(emp -> System.out.println("Lowest emp salary: " + emp.getName() + "-" + emp.getSalary()));

    }


}

