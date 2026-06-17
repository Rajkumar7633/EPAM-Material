package MidGCSTREAM.EmployeeQuestion;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.util.Collections.list;

class Employee1 {
    private String name;
    private double salary;
    private int experience;

    public Employee1(String name, double salary, int experience) {
        this.name = name;
        this.salary = salary;
        this.experience = experience;
    }

    public String getName() {
        return name;
    }

    public double getSalary() {
        return salary;
    }

    public int getExperience() {
        return experience;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    @Override
    public String toString() {
        return name + " | Salary: " + salary + " | Exp: " + experience;
    }
}

class Main1 {
    public static void main(String[] args) {

        List<Employee1> employee = List.of(
                new Employee1("Raj", 50000, 3),
                new Employee1("Amit", 70000, 6),
                new Employee1("Neha", 60000, 8),
                new Employee1("Sita", 40000, 2),
                new Employee1("Ravi", 80000, 10)
        );
        double threshold = 55000;

        // Filter employees whose salary > threshold

        List<Employee1> filterBySalary = employee.stream().filter(e -> e.getSalary() > threshold).collect(Collectors.toList());
        System.out.println(filterBySalary);

        // sort by name(ascending)
        List<Employee1> sortedByName = employee.stream().sorted(Comparator.comparing(Employee1::getName)).collect(Collectors.toList());
        System.out.println(sortedByName);

        // uppercase Names
        List<String> upperCaseNames = employee.stream().map(e -> e.getName().toUpperCase()).collect(Collectors.toList());
        System.out.println(upperCaseNames);

        //Experience > 5 and increase salary by 10 %
        List<Employee1> updateEmployee = employee.stream().map(e -> {
            if(e.getExperience() > 5){
                return  new Employee1(
                        e.getName(),
                        e.getSalary() * 1.10,
                        e.getExperience()
                );
            }
            return e;
        })
                .collect(Collectors.toList());
        System.out.println(updateEmployee);
        List<Integer> ist1=List.of(1,2,3,4,5);
//        List<Integer> result= IntStream.range(0,ist1.size()/2).mapToObj(i->ist1.get(i)+ist1.get(ist1.size()-1-i)).collect(Collectors.toList());
        List<Integer> result = IntStream.range(0, (ist1.size()+1) / 2).mapToObj(i -> {
            if(i==ist1.size()-1-i){
                return ist1.get(i);
            }
            return ist1.get(i) + ist1.get(ist1.size() - 1 -i);
        }).collect(Collectors.toList());
        System.out.println(result);

//        // Convert List<String> → Unique Sorted Integers (Descending)
//        List<String> strArr= Arrays.asList("1,2,3", "3,4,5", "6,abc,7", "8,9,10", "10,2,4");
//        List<Integer> result1 = strArr.stream()
//                .flatMap(s -> Arrays.stream(s.split(",")))
//                .map(s -> s.matches("\\d+"))
//                .map(Integer::parseInt)
//                .distinct()
//                .sorted(Comparator.reverseOrder())
//                .collect(Collectors.toList());
//
//        System.out.println(result);


        // Integer -> Stream -> Sum of Digits
        Integer num = 12345;
        int sum = num.toString().chars().map(c -> c - '0').sum();
        System.out.println(sum);

        // Question
//        list = ["file_28", "file_" , "file_56" , "file_122" ]
//
//        output = file_ , file_28, file_56, file_122

        List<String> list= Arrays.asList("file_28", "file_" , "file_56" , "file_122");
        list.sort((a, b)->{
            int numA = helper(a);
            int numB = helper(b);
           return  Integer.compare(numA, numB);
        });
        System.out.println(list);

    }

    public static  int helper(String s){
        String st = s.substring(5);
        if(st.isEmpty()){
            return Integer.MIN_VALUE;
        }
        return Integer.parseInt(st);

    }
}
