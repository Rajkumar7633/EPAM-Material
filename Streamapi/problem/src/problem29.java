
//Q29) Given a list of employees, group them by department and list only employee names.
import java.util.*;
import java.util.stream.Collectors;

public class problem29 {

    static class Employee{
        private String name;
        private String dept;

        Employee(String name, String dept){
            this.name = name;
            this.dept = dept;
        }

        public String getName() {
            return name;
        }

        public String getDept() {
            return dept;
        }
    }

    public static void main(String[] args) {
        List<Employee> list = Arrays.asList(
                new Employee("Raj", "SDE"),
                new Employee("Krishna", "HR")
        );

        Map<String,List<String>> map = list.stream().collect(Collectors.groupingBy(Employee::getDept,Collectors.mapping(Employee::getName, Collectors.toList())));

        System.out.println(map);

    }
}
