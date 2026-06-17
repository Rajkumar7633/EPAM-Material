package MidGCSTREAM.EmployeeQuestion;

import javax.sound.midi.Soundbank;
import java.util.*;
import java.util.stream.Collectors;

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

    @Override
    public String toString() {
        return "Employee{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", salary=" + salary +
                ", gender='" + gender + '\'' +
                ", deptName='" + deptName + '\'' +
                ", city='" + city + '\'' +
                ", yearOfJoining=" + yearOfJoining +
                '}';
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public long getSalary() { return salary; }
    public String getGender() { return gender; }
    public String getDeptName() { return deptName; }
    public String getCity() { return city; }
    public int getYearOfJoining() { return yearOfJoining; }
}

class Main {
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

        // Group the employees by city

        Map<String, List<Employee>> byCity = empList.stream().collect(Collectors.groupingBy(Employee::getCity));
        System.out.println(byCity);

        //Group the employee By age
        Map<Integer,List<Employee>> byAge = empList.stream().collect(Collectors.groupingBy(Employee::getAge));
        System.out.println(byAge);

        // find the count of male and female employees present in the orgs

        Map<String, Long> genderCount = empList.stream().collect(Collectors.groupingBy(Employee::getGender, Collectors.counting()));
        System.out.println(genderCount);

        // count male and female in each department

        Map<String, Map<String, Long>> result = empList.stream().collect(Collectors.groupingBy(Employee::getDeptName, Collectors.groupingBy(Employee::getGender, Collectors.counting())));
        System.out.println(result);

        // print the name of all distinct department in organaiztion

        List<String> deptdis = empList.stream().map(Employee::getDeptName).distinct().toList();
        System.out.println(deptdis);

        System.out.println("-------------------------Employee with age 28 -----------------------------------");


        // Employee with age > 28

       empList.stream().filter(age -> age.getAge() > 28).forEach(System.out::println);


       System.out.println("----------------------Oldest Employee------------------------------");

       // Oldest Employueee (max age)
        Employee oldes = empList.stream().max(Comparator.comparing(Employee::getAge)).get();
        System.out.println(oldes);

        // Average Age of male & Female
        System.out.println("-------------------------Average age of male and female ------------------------------");

        Map<String, Double> avgAge = empList.stream().collect(Collectors.groupingBy(Employee::getGender, Collectors.averagingDouble(Employee::getAge)));
        System.out.println(avgAge);

        System.out.println("------------------Average Age by Gender in Each Department --------------------------");

        // average Age by Gender in Each department
        Map<String, Map<String, Double>> aveAgeDept  = empList.stream().collect(Collectors.groupingBy(Employee::getDeptName, Collectors.groupingBy(Employee::getGender, Collectors.averagingInt(Employee::getAge))));
        System.out.println(aveAgeDept);

        // Number of employees in each department
        System.out.println("-----------------------------------Number of Employeee in each department----------------");

        Map<String, Long> deptCount = empList.stream().collect(Collectors.groupingBy(Employee::getDeptName, Collectors.counting()));
        System.out.println(deptCount);


        System.out.println("--------------------++++++++++++++++++Longest Serving employeee+-------------------------");
        //Longest -serving employee(earliest joingin year)

        Employee longgestServing = empList.stream().min(Comparator.comparing(Employee::getYearOfJoining)).get();
        System.out.println(longgestServing);

        // Longest Serving employee in each department
        System.out.println("--------------------________________----------Longest Employee in each department------------------");

        Map<String, Optional<Employee>> result1 = empList.stream().collect(Collectors.groupingBy(Employee::getDeptName, Collectors.minBy(Comparator.comparing(Employee::getYearOfJoining))));
        System.out.println(result1);


        // average Age of gender  in each departement
        System.out.println("-------------------------Average age of gender in each department ------------------");

        Map<String, Map<String, Double>> aveage = empList.stream().collect(Collectors.groupingBy(Employee::getDeptName, Collectors.groupingBy(Employee::getGender,Collectors.averagingInt(Employee::getAge))));
        System.out.println(aveage);

        // Yongest Female Employeee

        System.out.println("---------------------------yongest Employeee ----------------");
        Employee yongestFemale = empList.stream().filter(e -> e.getGender().equals("F")).min(Comparator.comparing(Employee::getAge)).get();

        System.out.println(yongestFemale);

        // find employee whose age is greate then 30 and less then 30

        System.out.println("------------------------whose age greateer then 30 and less then 30---------------------------------------");
        Map<Boolean, List<Employee>> partition = empList.stream().collect(Collectors.partitioningBy(e -> e.getAge() > 30));
        System.out.println(partition);

        // Departement with highest number of employees
        System.out.println("--------------------------------Departement with highest number of employees------------------------------");
        String dept = empList.stream()
                .collect(Collectors.groupingBy(Employee::getDeptName, Collectors.counting()))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .get()
                .getKey();
        System.out.println(dept);

        // Check if any employee from HR department
        System.out.println("-----------------------Check if any employee from HR department-------------------------------------------");
        boolean isHRPresent = empList.stream().anyMatch(e -> e.getDeptName().equals("HR"));
        System.out.println(isHRPresent);

        //Department having more than 3 employees
        System.out.println("-------------------------------------Department having more than 3 employees-----------------------------");
        empList.stream()
                .collect(Collectors.groupingBy(Employee::getDeptName,Collectors.counting()))
                .entrySet()
                .stream()
                .filter(e -> e.getValue() > 3).forEach(e -> System.out.println(e.getKey()));

        // Find all employees who live in "Blore" city, sort them by name, and print the names.
        System.out.println("------------------------Find all employees who live in Blore city, sort them by name, and print the names.-----------------------------------------------");

        empList.stream()
                .filter(e -> e.getCity().equals("Blore"))
                .sorted(Comparator.comparing(Employee::getName))
                .map(Employee::getName)
                .forEach(System.out::println);

        //Find the total number of employees in the organization
        System.out.println("----------------------Find the total number of employees in the organization-------------------");

        long total =empList.stream().count();
        System.out.println(total);

    }
}