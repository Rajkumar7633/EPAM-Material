//Q28) Given a list of employees, find the average salary of all employees.

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class problem28 {
    static  class  Employee {
        private String name;
        private double salary;

        Employee(String name, double salary){
            this.name = name;
            this.salary = salary;
        }

        public String getName() {
            return name;
        }

        public double getSalary() {
            return salary;
        }
    }
    public static void main(String[] args) {

        List<Employee> list = Arrays.asList(
                new Employee("Raj", 30000),
                new Employee("Krishna", 450000)
        );

        double salary = list.stream().mapToDouble(Employee::getSalary).average().orElse(0.0);
        System.out.println(salary);

    }
}
