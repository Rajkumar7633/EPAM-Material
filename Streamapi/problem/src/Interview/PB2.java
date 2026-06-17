package Interview;

//🧩 PROBLEM
//
//Given:
//
//Employee("Raj", 25)
//Employee("Amit", 30)
//
//👉 Convert to:
//
//        {Raj=25, Amit=30}

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class Employee {
    String name;
    int age;

    Employee(String name, int age) {
        this.name = name;
        this.age = age;
    }
}

public class PB2 {
    public static void main(String[] args) {
        List<Employee> list = Arrays.asList(
                new Employee("Raj", 25),
                new Employee("Amit", 30)
        );

        Map<String , Integer> map = list.stream()
                .collect(Collectors.toMap(
                        e -> e.name,
                        e -> e.age
                ));

        System.out.println(map);

    }
}
