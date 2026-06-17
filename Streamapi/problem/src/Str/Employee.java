package Str;

import java.util.*;
import java.util.stream.*;

class Employee {
    private int id;
    private String name;
    private int age;
    private long salary;
    private String gender;
    private String deptName;
    private String city;
    private int yearOfJoining;

    public Employee(int id, String name, int age, long salary, String gender,
                    String deptName, String city, int yearOfJoining) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.salary = salary;
        this.gender = gender;
        this.deptName = deptName;
        this.city = city;
        this.yearOfJoining = yearOfJoining;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public long getSalary() { return salary; }
    public String getGender() { return gender; }
    public String getDeptName() { return deptName; }
    public String getCity() { return city; }
    public int getYearOfJoining() { return yearOfJoining; }

    @Override
    public String toString() {
        return name + " " + deptName + " " + salary;
    }
}

class EmployeeStreamQuestions {

    public static void main(String[] args) {

        List<Employee> empList = new ArrayList<>();

        empList.add(new Employee(1, "Yanksha", 28, 123, "F", "HR", "Blore", 2020));
        empList.add(new Employee(2, "Francesca", 29, 120, "F", "HR", "Hyderabad", 2015));
        empList.add(new Employee(3, "Ramesh", 30, 115, "M", "HR", "Chennai", 2014));
        empList.add(new Employee(4, "Melanie", 32, 125, "F", "HR", "Chennai", 2013));
        empList.add(new Employee(5, "Padma", 22, 150, "F", "IT", "Noida", 2013));
        empList.add(new Employee(6, "Milad", 27, 140, "M", "IT", "Gurugram", 2017));
        empList.add(new Employee(7, "Uzma", 26, 130, "F", "IT", "Pune", 2016));
        empList.add(new Employee(8, "Ali", 23, 145, "M", "IT", "Trivandam", 2015));
        empList.add(new Employee(9, "Ram", 25, 160, "M", "IT", "Blore", 2010));

        // Group the employees by city.
//       Map<String, List<Employee>> gpc = empList.stream().collect(Collectors.groupingBy(Employee::getCity));
//        System.out.println(gpc);

//        Group the employees by age.
//        Map<Integer, List<Employee>> GEA = empList.stream().collect(Collectors.groupingBy(Employee::getAge));
//        System.out.println(GEA);

//        Find the count of male and female employees present in the organization.

//       Map<String,Long> co = empList.stream()
//               .collect(Collectors.groupingBy(
//                       Employee::getGender,Collectors.counting()
//               ));
//        System.out.println(co);

        // . Find the count of male and female employees present in each department.

//        Map<String, Map<String , Long>> result = empList.stream()
//                .collect(Collectors.groupingBy(
//                        Employee::getDeptName,
//                        Collectors.groupingBy(
//                                Employee::getGender,
//                                Collectors.counting()
//                        )
//                ));
//
//        System.out.println(result);

//        Print the names of all distinct departments in the organization.
//
//        List<String> result = empList.stream()
//                .map(Employee::getDeptName)
//                .distinct().collect(Collectors.toList());
//        System.out.println(result);

//        Print the names of all distinct departments in the organization.

//        empList.stream()
//                .filter(e -> e.getAge() > 28).forEach(System.out::println);

        // Find the maximum age (Oldest employee) in the organization
//        Optional<Employee> oldest = empList.stream()
//                .max(Comparator.comparingInt(Employee::getAge));
//        System.out.println(oldest.get());

        // average age male & female
//        Map<String, Double> result = empList.stream()
//                .collect(Collectors.groupingBy(
//                        Employee::getGender,
//                        Collectors.averagingInt(Employee::getAge)
//                ));

//        Avg age by gender in each department

//        Map<String, Map<String, Double>> result = empList.stream()
//                        .collect(Collectors.groupingBy(
//                                Employee::getDeptName,
//                                Collectors.groupingBy(
//                                        Employee::getGender,
//                                        Collectors.averagingInt(Employee::getAge)
//                                )
//                        ));

//        Number of employees per department
//        Map<String, Long> result = empList.stream()
//                        .collect(Collectors.groupingBy(
//                                Employee::getDeptName,
//                                Collectors.counting()
//                        ));

        // Longest-serving employee (oldest by joining year)
//        Employee result = empList.stream()
//                        .min(Comparator.comparingInt(Employee::getYearOfJoining)).get();

//        Longest-serving employee in each department
//        Map<String , Employee> result= empList.stream().collect(Collectors.groupingBy(
//                Employee::getDeptName,
//                Collectors.collectingAndThen(
//                        Collectors.minBy(Comparator.comparingInt(Employee::getYearOfJoining)), Optional::get
//                )
//        ));

//        Avg age by gender in each department
//        Map<String, Map<String, Double>> result =
//                empList.stream()
//                                .collect(Collectors.groupingBy(
//                                        Employee::getDeptName,
//                                        Collectors.groupingBy(
//                                                Employee::getGender,
//                                                Collectors.averagingInt(Employee::getAge)
//                                        )
//                                ));

//        Youngest female employee

//        Employee result = empList.stream()
//                        .filter(e -> e.getGender().equalsIgnoreCase("F"))
//                                .min(Comparator.comparingInt(Employee::getAge)).get();

//        Youngest employee in each department

//        Map<String, Employee> result =
//                empList.stream()
//                        .collect(Collectors.groupingBy(
//                                Employee::getDeptName,
//                                Collectors.collectingAndThen(
//                                        Collectors.minBy(Comparator.comparingInt(Employee::getAge)),
//                                        Optional::get
//                                )
//                        ));

//        Partition employees by age (>30 and ≤30)
//        Map<Boolean, List<Employee>> result =
//                empList.stream()
//                                .collect(Collectors.partitioningBy(e -> e.getAge()> 30));

//        Department with highest number of employees
//        String result = empList.stream()
//                .collect(Collectors.groupingBy(
//                        Employee::getDeptName,
//                        Collectors.counting()
//                ))
//                .entrySet()
//                .stream()
//                .max(Map.Entry.comparingByValue())
//                .get()
//                .getKey();


//        18. Any employee from HR department?
//        boolean result = empList.stream()
//                        .anyMatch(e -> e.getDeptName().equals("HR"));

        //19. Departments with more than 3 employees

//        empList.stream()
//                        .collect(Collectors.groupingBy(
//                                Employee::getDeptName,
//                                Collectors.counting()))
//                                .entrySet()
//                                        .stream().filter(e -> e.getValue() > 3).forEach(e -> System.out.println(e.getKey()));

//        . Employees in "Blore", sorted by name

//        empList.stream()
//                        .filter(e -> e.getCity().equals("Blore"))
//                                .sorted(Comparator.comparing(Employee::getName))
//                                        .map(Employee::getName)
//                                                .forEach(System.out::println);

//        // Total Number of employees
//        long result = empList.stream().count();

        // Employee count in every department
//        Map<String , Long> result =
//                empList.stream()
//                                .collect(Collectors.groupingBy(
//                                        Employee::getDeptName,
//                                        Collectors.counting()
//                                ));

//        . Department with highest number of employees
//        String result = empList.stream()
//                        .collect(Collectors.groupingBy(
//                                Employee::getDeptName,
//                                Collectors.counting()
//                        ))
//                                .entrySet()
//                                        .stream()
//                                                .max(Map.Entry.comparingByValue())
//                                                        .get()
//                                                                .getKey();

        // Sort employees by age and name
//        empList.stream()
//                        .sorted(Comparator.comparing(Employee::getAge).thenComparing(Employee::getName)).forEach(System.out::println);

//        Average and total salary
//        Double avgSalary = empList.stream().collect(Collectors.averagingLong(Employee::getSalary));
//        Long totalSalary =empList.stream().collect(Collectors.summingLong(Employee::getSalary));
//        System.out.println("Avg: "+ avgSalary);
//        System.out.println("Total: "+ totalSalary);

        // Average salary of each department
//        Map<String, Double> result = empList.stream()
//                .collect(Collectors.groupingBy(
//                        Employee::getDeptName,
//                        Collectors.averagingLong(Employee::getSalary)
//                ));

        //Avg salary by gender in each department
//        Map<String, Map<String, Double>>result = empList.stream()
//                        .collect(Collectors.groupingBy(
//                                Employee::getDeptName,
//                                Collectors.groupingBy(
//                                        Employee::getGender,
//                                        Collectors.averagingLong(Employee::getSalary)
//                                )
//                        ));

//        . Employees earning > avg salary of their department
//
//        Map<String, Double> result = empList.stream().collect(Collectors.groupingBy(
//                Employee::getDeptName,Collectors.averagingLong(Employee::getSalary)
//        ));
//        empList.stream().filter(e -> e.getSalary()> result.get(e.getDeptName())).forEach(System.out::println);

//        Highest salary in organization

//        long result = empList.stream()
//                .mapToLong(Employee::getSalary).max().getAsLong();

//        Second highest salary
//        long result = empList.stream()
//                        .map(Employee::getSalary)
//                                .distinct()
//                                        .sorted(Comparator.reverseOrder()).skip(1).findFirst().get();
//        Employees whose name starts with "J"
//          empList.stream().filter(e -> e.getName().startsWith("J")).forEach(System.out::println);

//        Employees age < 30 in HR
//        empList.stream()
//                .filter(e -> e.getDeptName().equals("HR") && e.getAge() < 30).forEach(System.out::println);

//        Nth highest salary
//        int n = 3;
//        long result = empList.stream()
//                .map(Employee::getSalary)
//                .distinct()
//                .sorted(Comparator.reverseOrder())
//                .skip(n -1)
//                .findFirst()
//                .orElse(0L);

//        Top 3 highest salary employees
//        empList.stream()
//                        .sorted(Comparator.comparingLong(Employee::getSalary).reversed()).limit(3).forEach(System.out::println);

//        Top 2 highest salary in each department
//        Map<String, List<Employee>> result =  empList.stream()
//                .collect(Collectors.groupingBy(
//                        Employee::getDeptName,
//                        Collectors.collectingAndThen(
//                                Collectors.toList(),
//                                list -> list.stream()
//                                        .sorted(Comparator.comparingLong(Employee::getSalary).reversed()).limit(2).toList()
//                        )
//                ));

//        Highest salary based on gender
//        Map<String, Optional<Employee>> result = empList.stream().collect(Collectors.groupingBy(
//                Employee::getGender,
//                Collectors.maxBy(Comparator.comparingLong(Employee::getSalary))
//        ));
//        Lowest salary in organization
//        long result = empList.stream().mapToLong(Employee::getSalary).min().getAsLong();

        // Sort salaries ascending
        empList.stream()
                        .map(Employee::getSalary)
                                .sorted().forEach(System.out::println);

        // Sort salaries descending
        empList.stream().map(Employee::getSalary).sorted(Comparator.reverseOrder()).forEach(System.out::println);

//                System.out.println(result);




    }

}
