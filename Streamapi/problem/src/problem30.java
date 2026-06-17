import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//Q30) Given a list of employees, find the department with maximum employees.
public class problem30 {

    static class Employee{
        private  String name;
        private String dept;

        Employee(String name, String dept){
            this.name = name;
            this.dept = dept;
        }

        public String getDept() {
            return dept;
        }

        public String getName() {
            return name;
        }
    }

    public static void main(String[] args) {

        List<Employee> list = Arrays.asList(

                new Employee("Raj", "SDE"),
                new Employee("Krishna", "SDE"),
                new Employee("Apurva", "HR")
        );


        String max = list.stream().collect(Collectors.groupingBy(Employee::getDept, Collectors.counting())).entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);

        System.out.println("Dept with max employee: "+ max);
    }


}
