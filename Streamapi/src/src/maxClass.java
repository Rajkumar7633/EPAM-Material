/// find longest string in the  list

import java.util.Comparator;
import java.util.List;
import java.util.Optional;


class Employee{

    String name;
    double salary;

    Employee(String name, double salary){
        this.name = name;
        this.salary = salary;
    }

    public double getSalary() {
        return salary;
    }

    public String getName() {
        return name;
    }
}
public class maxClass {

//    public static void main(String[] args) {
//        List<String> list = List.of("Raj", "Vansh","Krishna", "Kartikey");
//
//        Optional<String> longest = list.stream().max(Comparator.comparing(String::length));
//        longest.ifPresent(System.out::println);
//    }


    public static void main(String[] args) {
        List<Employee> employees = List.of(
                new Employee("Raj", 1000000),
                new Employee("Krishna", 10000),
                new Employee("Vansh", 3000)
        );

        Optional<Employee> highestSalary = employees.stream().max(Comparator.comparing(Employee::getSalary));

        highestSalary.ifPresent(employee -> System.out.println(employee.name+ ":" +employee.salary));
    }
}
