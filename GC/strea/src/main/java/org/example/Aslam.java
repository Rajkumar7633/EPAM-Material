package org.example;

import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Aslam {

    static void main() {


        // Facorial using java streeam

        int n = 50;
        BigInteger factorial = IntStream.rangeClosed(1, n).mapToObj(BigInteger::valueOf).reduce(BigInteger.ONE, BigInteger::multiply);
        System.out.println(factorial);

        // Maximum element in array
//        int []arr = {10 ,20,99,25,8,45};

//        int max = Arrays.stream(arr).max().getAsInt();;
//        System.out.println(max);

        // Convett String to UpperCase

        List<String> names = List.of("raj", "ritik", "amit");

        names.stream().map(String::toUpperCase).forEach(System.out::println);

        //Employee - Max Salary Employee
        //Employee Class

        class Employee {
            int id;
            String name;
            double salary;
            String department;

            public Employee(int id, String name, double salary, String department) {
                this.id = id;
                this.name = name;
                this.salary = salary;
                this.department = department;
            }

            public double getSalary() {
                return salary;
            }

            public String getDepartment() {
                return department;
            }

            public String getName() {
                return name;
            }

            @Override
            public String toString() {
                return name + " - " + salary;
            }
        }

//        Find Employee with Highest Salary
        List<Employee> employees = Arrays.asList(
                new Employee(1, "Raj", 50000, "IT"),
                new Employee(2, "Priya", 75000, "Finance"),
                new Employee(3, "Arjun", 60000, "IT"),
                new Employee(4, "Neha", 80000, "HR")
        );

        Employee emp = employees.stream().max(Comparator.comparing(Employee::getSalary)).orElse(null);
        
        System.out.println("Highest Salary Employee: " + emp);

        // Highest Salary Employee in Each Department

        Map<String, Optional<Employee>> result =employees.stream().collect(Collectors.groupingBy(Employee::getDepartment,Collectors.maxBy(Comparator.comparing(Employee::getSalary))));

        System.out.println("Result: "+ result);


        //Find top 3 highest element in using dsa or stream in time complexity big of n
        int[] arr = {10, 5, 20, 8, 25, 15, 30};

        int first = Integer.MIN_VALUE;
        int second = Integer.MIN_VALUE;
        int third = Integer.MIN_VALUE;

        for (int num : arr) {
            if (num > first) {
                third = second;
                second = first;
                first = num;
            } else if (num > second && num != first) {
                third = second;
                second = num;
            } else if (num > third && num != second && num != first) {
                third = num;
            }
        }

        System.out.println("1st Highest: " + first);
        System.out.println("2nd Highest: " + second);
        System.out.println("3rd Highest: " + third);

        // any other approach

        Arrays.sort(arr);
        System.out.println("1st Highest: "+ arr[arr.length - 1]);
        System.out.println("2nd Highest: "+ arr[arr.length - 2]);
        System.out.println("3rd Highest: "+ arr[arr.length - 3]);


        String str = "aabbcdefd";
        List<Character> result1 = str.chars().mapToObj(c -> (char)c).collect(Collectors.groupingBy(
                ch -> ch,
                LinkedHashMap::new,
                Collectors.counting())).entrySet().stream().filter(entry -> entry.getValue()==1)
                .map(entry  -> entry.getKey()).limit(2).toList();
        System.out.println("Result1: " + result1);

        //Character Frequency Using Stream

        String str1= "My name is Raj Kumar Raj";

        Map<Character, Long> count = str1.chars().mapToObj(c -> (char) c).filter(c -> c != ' ').collect(Collectors.groupingBy(
                ch -> ch, Collectors.counting()
        ));

        System.out.println("Count : "+ count);


        
    }
}
