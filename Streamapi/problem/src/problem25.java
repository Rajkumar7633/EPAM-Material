
import  java.util.*;
//Q25) Given a list of employees, get a list of employee names sorted by salary./
public class problem25 {

    static  class Employee{
        private String name;

        private  double salary;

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
                new Employee("Raj" , 600303),
                new Employee("Krishna", 59322),
                new Employee("Vansh", 7909909)
        );

        List<String> maxi = list.stream().sorted(Comparator.comparing(Employee::getSalary)).map(Employee::getName).toList();
        System.out.println(maxi);
    }
}
