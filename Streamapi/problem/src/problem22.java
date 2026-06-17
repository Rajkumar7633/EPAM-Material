//Q22) Given a list of employees, find the total salary paid.
import java.util.*;
import java.util.List;


public class problem22 {

    static class Employee{
       private int id;
       private String name;
       private double salary;

       Employee(int id, String name, double salary) {
           this.id = id;
           this.name = name;
           this.salary = salary;
       }
        public double getSalary() {
            return salary;
        }
    }

    public static void main(String[] args) {
        List<Employee> list = Arrays.asList(
                new Employee(1, "John", 50000),
                new Employee(2, "David", 60000),
                new Employee(3, "Mary", 55000)
        );
        double totalSal = list.stream().mapToDouble(Employee::getSalary).sum();

        System.out.println("Total Salary:  " + totalSal);
    }
}
