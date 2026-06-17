package org.example.Stream;

import java.util.List;
import java.util.Set;

public class main {

    public static void main(String[] args) {
        List<Employee> employees = List.of(
                new Employee("E001", "Rahul Sharma", List.of("Java", "Spring Boot", "Microservices"), "Backend"),
                new Employee("E002", "Priya", List.of("React", "JavaScript", "TypeScript"), "Frontend"),
                new Employee("E003", "Amit Kumar", List.of("Python", "Django", "AWS", "JavaScript"), "Backend"),
                new Employee("E004", "Neha Singh", List.of("Docker", "Kubernetes", "Terraform"), "DevOps"),
                new Employee("E005", "Arjun Patel", List.of("Java", "Kafka", "Redis", "JavaScript"), "Backend"),
                new Employee("E006", "Sneha Gupta", List.of("Angular", "RxJS", "HTML"), "Frontend"),
                new Employee("E007", "Vikram Reddy", List.of("Selenium", "JUnit", "Postman"), "QA"),
                new Employee("E008", "Pooja Mehta", List.of("SQL", "PostgreSQL", "Data Modeling", "JavaScript"), "Database")
        );

        // Java Skill wale employees ke name

        List<String> javaEmpl = employees.stream().filter(e -> e.skills().contains("Java")).map(Employee::name).toList();
        System.out.println("Java Employee: "+ javaEmpl);

        // c++ skill wale employee ke name

        List<String> cppemployee = employees.stream().filter(e -> e.skills().contains("c++")).map(Employee::name).toList();
        System.out.println("CPP employee: "+ cppemployee);

        //Priya ke skill se at least 1 match wale employee

        List<String> priya=employees.stream().filter(e -> e.name().equalsIgnoreCase("Priya")).flatMap(emp -> emp.skills().stream()).toList();

        List<String> matchedWithPriya = employees.stream()
                .filter(e -> {
                    List<String> list = e.skills();
                    for(String skill: list) {
                        if(priya.contains(skill)) return true;
                    }
                    return false;
                })

                .map(Employee::name)
                .toList();

        System.out.println(matchedWithPriya);
        System.out.println("Total employees: " + employees.size());
//        employees.forEach(System.out::println);
    }
    record Employee(String id, String name, List<String> skills, String department) {}

}
