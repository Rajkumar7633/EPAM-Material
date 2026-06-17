package Interview;

import java.util.*;
import java.util.stream.Collectors;

//“Find highest salary employee in each department using Stream API”

class Employee1 {
    String name;
    String dept;
    double salary;

    Employee1(String name, String dept, double salary) {
        this.name = name;
        this.dept = dept;
        this.salary = salary;
    }

    public String toString() {
        return name + " " + dept + " " + salary;
    }
}

public class PB5 {

    public static void main(String[] args) {

        List<Employee1> list = Arrays.asList(
                new Employee1("Raj", "IT", 50000),
                new Employee1("Amit", "IT", 70000),
                new Employee1("Neha", "HR", 60000),
                new Employee1("Pooja", "HR", 80000)
        );

//        Map<String, Optional<Employee1>> result =
//                list.stream()
//                        .collect(Collectors.groupingBy(
//                                e -> e.dept,
//                                Collectors.maxBy(Comparator.comparingDouble(e -> e.salary))
//                        ));
//
//        result.forEach((dept, emp)->
//                System.out.println(dept+ " "+ emp.get()));

        // using single pass
        Map<String, Employee1> result = list.stream()
                .collect(Collectors.toMap(
                        e -> e.dept,
                        e -> e,
                        (e1, e2) -> e1.salary > e2.salary ? e1 : e2
                ));
        result.forEach((k , v) -> System.out.println(k + "->  "+ v));
    }
}
