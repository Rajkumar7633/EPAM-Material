// Q23) Given a list of employees, group employees by gender and count them.

import java.util.*;
import java.util.stream.Collectors;

public class problem23 {

   static class Employee{
        private int id;
        private String name;
        private String gender;


        Employee(int id, String name, String gender){
            this.name = name;
            this.id = id;
            this.gender = gender;
        }

       public String getGender() {
           return gender;
       }
   }

    public static void main(String[] args) {
        List<Employee> list = Arrays.asList(
                new Employee(1, "Raj","Male"),
                new Employee(2, "Vansh", "Male"),
                new Employee(3, "Yogika", "Female")
        );

        Map<String,Long> cu = list.stream().collect(Collectors.groupingBy(Employee::getGender,Collectors.counting()));

        System.out.println(cu);
    }


}
