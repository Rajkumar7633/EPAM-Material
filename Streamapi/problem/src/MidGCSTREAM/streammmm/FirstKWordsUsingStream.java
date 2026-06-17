package MidGCSTREAM.streammmm;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;



public class FirstKWordsUsingStream {


    public static void main(String[] args) {
        String sentence = "Java is a powerful programing language";

        int k = 3;

        String res = Arrays.stream(sentence.split(" ")).limit(k).collect(Collectors.joining(" "));
        System.out.println(res);


        Double a = 0.1 + 0.2;
        Double b = 0.3;

//        System.out.println(a==b);

//        try{
//           return 1;
//        }
//        finally {
//            System.out.println("Finally");
//        }

        try{
            try {
                throw  new Exception();
            }catch (NullPointerException e) {}
        } catch (Exception e){
            System.out.println("Handle Here");
        }


        // Email Domain Count

        class Employee{
            private  String email;
            Employee(String email){
                this.email = email;
            }

            public String getEmail() {
                return email;
            }

            public void setEmail(String email) {
                this.email = email;
            }
        }


        List<Employee> employee = List.of(new Employee("rg7633023155@gmail.com"),
               new Employee("raj@yashoo.com"),
                new Employee("test@gmail.com"));
        Map<String, Long> domain = employee.stream().map(e -> e.getEmail().split("@")[1]).collect(Collectors.groupingBy(d -> d, Collectors.counting()));

        domain.forEach((d, c)-> System.out.println(d + " : "+ c));


        // Sealed Class
//        public sealed  class Shape permits Circle, Rectangle { }
//        public final class Circle extends  Shape;
//        public final class Rectangle extends  Shape;
        // Non other class si created

        // For Reacord Class
        // public record Employee(String name, int salary){}
        // Employee.e = new Employee("Raj", 404040);
        // e.name() // getter



    }
}
