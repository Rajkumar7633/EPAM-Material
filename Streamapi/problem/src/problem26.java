import java.util.*;
//Q26) Given a list of employees, check if any employee belongs to HR department.

public class problem26 {

    static  class Employee{
        private String name;

        private String department;

        Employee(String name, String department){
            this.name = name;
            this.department = department;
        }

        public String getName() {
            return name;
        }

        public String getDepartment() {
            return department;
        }

    }

    public static void main(String[] args) {
        List<Employee> list = Arrays.asList(
                new Employee("Raj", "Software Developer"),
                new Employee("Krishna", "HR"),
                new Employee("Vansh", "HR")
        );


        boolean  maxi = list.stream().anyMatch(emp -> emp.getDepartment().equalsIgnoreCase("HR"));


        System.out.println(maxi);
    }
}
