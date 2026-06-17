//Q27) Given a list of employees, check if all employees have salary greater than 10,000.
import  java.util.*;
public class problem27 {

    static  class Employee{
        private String name;
        private  double salary;


        Employee(String name, double salary){
            this.name =name;
            this.salary = salary;
        }

        public double getSalary() {
            return salary;
        }
    }

    public static void main(String[] args) {
        List<Employee>  list = Arrays.asList(
                new Employee("Raj" , 27500),
                new Employee("Krishna", 15000),
                new Employee("Saurabh", 9000)
        );

        boolean checksalary = list.stream().anyMatch(emp -> emp.getSalary() > 10000);
        System.out.println(checksalary);
    }

}
