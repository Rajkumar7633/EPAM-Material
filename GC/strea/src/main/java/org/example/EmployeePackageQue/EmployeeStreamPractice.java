package org.example.EmployeePackageQue;

import com.sun.source.tree.Tree;
import org.w3c.dom.ls.LSInput;

import java.util.*;
import java.util.function.Function;
import java.util.stream.*;

public class EmployeeStreamPractice {

    static class Employee {
        private int id;
        private String name;
        private int age;
        private String department;
        private double salary;

        public Employee(int id, String name, int age, String department, double salary) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.department = department;
            this.salary = salary;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }

        public String getDepartment() {
            return department;
        }

        public double getSalary() {
            return salary;
        }

        @Override
        public String toString() {
            return "Employee{" +
                    "id=" + id +
                    ", name='" + name + '\'' +
                    ", age=" + age +
                    ", department='" + department + '\'' +
                    ", salary=" + salary +
                    '}';
        }
    }

    public static void main(String[] args) {

        List<Employee> employees = Arrays.asList(
                new Employee(101, "Anuj", 25, "IT", 55000),
                new Employee(102, "Amit", 32, "HR", 75000),
                new Employee(103, "Rahul", 28, "Finance", 68000),
                new Employee(104, "Priya", 35, "IT", 90000),
                new Employee(105, "Neha", 24, "Finance", 48000),
                new Employee(106, "Arjun", 40, "HR", 85000),
                new Employee(107, "Karan", 29, "IT", 72000),
                new Employee(108, "Sneha", 31, "Marketing", 62000),
                new Employee(109, "Aakash", 26, "IT", 55000),
                new Employee(110, "Rohit", 45, "Operations", 95000),
                new Employee(111, "Anuj", 25, "IT", 55000), // duplicate
                new Employee(112, "Meera", 38, "Finance", 81000)
        );

        // Write your stream solutions here

//        1. Print all employee names
        employees.stream().map(Employee::getName).forEach(System.out::println);

        System.out.println("------------------------------------------------------");

//        Print all salaries
        employees.stream().map(Employee::getSalary).forEach(System.out::println);

        System.out.println("---------------------------------------------------------");
//        convert all names to uppercase
        employees.stream().map(Employee::getName).map(String::toUpperCase).forEach(System.out::println);

        System.out.println("------------------------------------------------------------");

//        Filter employees with salary > 60000
        employees.stream().filter(emp -> emp.getSalary() > 60000).forEach(System.out::println);

        System.out.println("-----------------------------------------------------------");

//        Filter employees age > 30
        employees.stream().filter(emp -> emp.getAge()> 30).forEach(System.out::println);

        //Count employees in IT
        System.out.println("---------------------------------------------------------------------");

        long itCount = employees.stream().filter(emp -> "IT".equals(emp.getDepartment())).count();

        System.out.println("ITCOUNT: "+ itCount);

        System.out.println("------------------------------------------------------------------------");

        // 7. Get first employee from HR

        Optional<Employee> firstEmployee = employees.stream().filter(emp -> "HR".equals(emp.getDepartment())).findFirst();

        firstEmployee.ifPresent(System.out::println);

        System.out.println("-------------------------------------------------------------------------------");

        // 8. Find any employee from Finance

        Optional<Employee> anyEmployee = employees.stream().filter(emp -> "Finance".equals(emp.getDepartment())).findAny();

        anyEmployee.ifPresent(System.out::println);

        System.out.println("------------------------------------------------------------------------------");

        //Check if all employees salary > 40000

        boolean checKALL = employees.stream().allMatch(emp -> emp.getSalary() > 40000);
        System.out.println("CheckALL: "+ checKALL);

        System.out.println("--------------------------------------------------------------------------------");

        // // 10. Check if any employee age < 25

        boolean checkAny = employees.stream().anyMatch(emp -> emp.getAge() < 25);
        System.out.println("CheckAny25: "+ checkAny);

        // 11. Check if none belong to Admin

        boolean checkAdmin = employees.stream().anyMatch(emp -> emp.getDepartment() != "Admin");
        System.out.println("CheckAdmin: "+ checkAdmin);

        // 12. Collect all names into list
        List<String> collectName = employees.stream().map(Employee::getName).collect(Collectors.toList());

        // 13. Collect all departments into set
        Set<String> departmentall = employees.stream().map(Employee::getDepartment).collect(Collectors.toSet());
        System.out.println("Departemnt: "+ departmentall);

        //// 14. Sum all salaries
        double sumTotalSalary = employees.stream().mapToDouble(Employee::getSalary).sum();
        System.out.println("SumTotalSalary: " + sumTotalSalary);

        //// 15. Average salary

        double averageSalary = employees.stream().mapToDouble(Employee::getSalary).average().orElse(0.0);
        System.out.println("Average Salary: "+ averageSalary);

        ////Find max salary employee

        Optional<Employee> maxSalaryEmployee = employees.stream().max(Comparator.comparing(Employee::getSalary));
        maxSalaryEmployee.ifPresent(System.out::println);

        /// / // 17. Find min age employee
        Optional<Employee> minAgeEmp = employees.stream().min(Comparator.comparing(Employee::getAge));
        minAgeEmp.ifPresent(System.out::println);

        //// 18. Sort by salary ascending
        List<Employee> SortBySalaryAsc = employees.stream().sorted(Comparator.comparing(Employee::getSalary))
                .collect(Collectors.toList());
        System.out.println("SortBySalaryAsc: " + SortBySalaryAsc);

        //// 19. Sort by salary descending
        List<Employee> SortBySalaryDesc = employees.stream().sorted(Comparator.comparing(Employee::getSalary)).toList().reversed();
        System.out.println("SortBySalaryDesc: " + SortBySalaryDesc);

        //// 20. Sort by department then salary

        List<Employee> sortByDepartment = employees.stream().sorted(Comparator.comparing(Employee::getDepartment).thenComparing(Employee::getSalary))
                .collect(Collectors.toList());
        System.out.println("SortedByDepartment: "+ sortByDepartment);

        // Sort by department then age then name
        List<Employee> sortByDepartmentAgeName= employees.stream().sorted(Comparator.comparing(Employee::getDepartment)
                .thenComparing(Employee::getAge).thenComparing(Employee::getName)).collect(Collectors.toList());
        System.out.println("SortByDepartmentName: " + sortByDepartmentAgeName);

//        22. Get second highest salary employee
        Optional<Employee> secondHighest = employees.stream().sorted(Comparator.comparing(Employee::getSalary).reversed()).skip(1).findFirst();
        secondHighest.ifPresent(System.out::println);

        //23. Get top 3 highest salary employees
        List<Employee> top3highestSalary = employees.stream().sorted(Comparator.comparing(Employee::getSalary).reversed()).limit(3).toList();
        System.out.println("top3highestSalary: " + top3highestSalary);

//       // 24. Skip first 2 employees

        List<Employee> skip2Highest = employees.stream().skip(2).collect(Collectors.toList());
        System.out.println("Skip2Highest: "+ skip2Highest);

        System.out.println("---------------------------------------------------------------------------------------");
        //// 25. Reverse list using streams
        List<Employee> reverseList= IntStream.range(0, employees.size()).mapToObj(i -> employees.get(employees.size() - 1 - i)).collect(Collectors.toList());
        System.out.println("ReverseList: " + reverseList);

        //// 26. Remove duplicate departments

        List<String> RemoveDuplicate = employees.stream().map(Employee::getDepartment).distinct().collect(Collectors.toList());
        System.out.println("RemoveDuplicate: "+ RemoveDuplicate);

        //// 27. Get employee names starting with A

        List<String> GetemployeeStartwithA = employees.stream().map(Employee::getName).filter(na -> na.startsWith("A")).collect(Collectors.toList());

        System.out.println("GetEmployee: "+ GetemployeeStartwithA);

        // 28. Count employees per department

        Map<String, Long> countEmployee = employees.stream().collect(Collectors.groupingBy(
                Employee::getDepartment,Collectors.counting()
        ));
        System.out.println("CountEmployee: "+ countEmployee);

        //// 29. Group employees by department

        Map<String, List<Employee>> GroupEmployee = employees.stream().collect(Collectors.groupingBy(Employee::getDepartment));

        System.out.println("GroupEmployee: " + GroupEmployee);


        //// 30. Partition employees salary > 70000
        Map<Boolean, List<Employee>> employeeSalary = employees.stream().collect(Collectors.partitioningBy(
                map -> map.getSalary()> 70000
        ));

        System.out.println("Partition Salary: " + employeeSalary);

        //ADVANCED COLLECTORS (31–40)
        // 31. Department → List of names

        Map<String,List<String>> depToName= employees.stream().collect(Collectors.groupingBy(
                Employee::getDepartment,
                Collectors.mapping(Employee::getName,Collectors.toList())
        ));

        System.out.println("DepToName: "+ depToName);

        //// 32. Department → Total salary

        Map<String, Double> depToSalary = employees.stream().collect(Collectors.groupingBy(
                Employee::getDepartment,
                Collectors.summingDouble(Employee::getSalary)));

        System.out.println("Dep to salary: "+ depToSalary);


        //  33. Department → Average salary
        Map<String, Double> deptoAvgSalary = employees.stream().collect(Collectors.groupingBy(
                Employee::getDepartment,
                Collectors.averagingDouble(Employee::getSalary)
        ));

        System.out.println("Aveg Salar: "+ deptoAvgSalary);

        // 34. // 34. Department → Highest salary employee

        Map<String, Optional<Employee>> deptoHighest = employees.stream().collect(Collectors.groupingBy(
                Employee::getDepartment,
                Collectors.maxBy(Comparator.comparing(Employee::getSalary))
        ));

        System.out.println("DepttoHighest: " + deptoHighest);

        //// 35. Department → Employee count

        Map<String, Long> DeptotCount = employees.stream().collect(Collectors.groupingBy(
                Employee::getDepartment,
                Collectors.counting()
        ));

        System.out.println("DeptoCount: "+ DeptotCount);


        // // 36. Collect names joined by comma

        String names = employees.stream().map(Employee::getName).collect(Collectors.joining(", "));
        System.out.println("Names: "+ names);


        //  // 37. Immutable list using collectingAndThen

        List<Employee> immutableType = employees.stream().collect(Collectors.collectingAndThen(
                Collectors.toList(),
                Collections::unmodifiableList
        ));

        System.out.println("Immutable Type: "+ immutableType);

        /// // 38. Reverse list using collectingAndThen

        List<Employee> ReverseList = employees.stream().collect(Collectors.collectingAndThen(
                Collectors.toList(),
                list -> list.reversed()
        ));

        System.out.println("Reversed List: "+ ReverseList);

        //// 39. Convert grouped result to TreeMap
        TreeMap<String, List<Employee>> treeMapResult = employees.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, TreeMap::new,Collectors.toList()));

        System.out.println("TreeMapResult: "+ treeMapResult);

        /// // 40. Nested grouping: Department → Age
        Map<String, Map<Integer,List<Employee>>> mestedGrouping = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.groupingBy(Employee::getAge)
                ));

        System.out.println("Nested prorammming: "+ mestedGrouping);



        // Find Duplicate Salaries
        Set<Double> duplicateSalaries = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getSalary,
                        Collectors.counting()))
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        System.out.println("duplicateSalaries: "+ duplicateSalaries);

        // // 42. Find employees whose salary is unique

        Map<Double, Long> salaryCountMap = employees.stream().collect(Collectors.groupingBy(Employee::getSalary, Collectors.counting()));
        List<Employee> uniqueSalaryEmp = employees.stream().filter(emp -> salaryCountMap.get(emp.getSalary())==1).collect(Collectors.toList());

        uniqueSalaryEmp.forEach(System.out::println);

        // Sort name by lenmgth then alphabetically
        List<String > sortedName = employees.stream().map(Employee::getName).sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder())).collect(Collectors.toList());
        System.out.println("SortedName: "+ sortedName);

        // Find Oldest Employee in each department

//        Map<String, Employee> oldestEmployeeByDept = employees.stream().collect(Collectors.groupingBy(Employee::getDepartment, Collectors.collectingAndThen(
//                Collectors.maxBy(Comparator.comparing(Employee::getAge)),Optional::get
//        )));

        Map<String, Employee> oldestEmployeeByDept = employees.stream().collect(Collectors.toMap(
                Employee::getDepartment,
                e -> e, (e1, e2) -> e1.getAge() >= e2.getAge() ? e1 : e2
        ));
         System.out.println("OldestEmplopyee: "+ oldestEmployeeByDept);


         //// 45. Find youngest employee in IT
        Employee youngestITEmployee = employees.stream().filter(emp -> "IT".equals(emp.getDepartment()))
                .min(Comparator.comparing(Employee::getAge)).orElse(null);

        System.out.println("Youngest Employee: "+ youngestITEmployee);

        // Salary Statistics
        DoubleSummaryStatistics salaryStats = employees.stream().collect(Collectors.summarizingDouble(
                Employee::getSalary
        ));

        System.out.println(salaryStats);


        // Get names sorted by salary descending

        List<String> nameBySalaryDesc = employees.stream()
                .sorted(
                        Comparator.comparing(Employee::getSalary).reversed()).map(Employee::getName).collect(Collectors.toList());
        System.out.println("nameBySalaryDesc: "+ nameBySalaryDesc);

        // map id -> name
        Map<Integer, String>  idToName = employees.stream().collect(Collectors.toMap(Employee::getId, Employee::getName));
        System.out.println(idToName);

        // Map department -> highest salary name
        Map<String, String> deptoHighestSalary = employees.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment,
                        Collectors.collectingAndThen(Collectors.maxBy(Comparator.comparing(Employee::getSalary)), opt -> opt.get().getName())));

        System.out.println(deptoHighestSalary);

        // Department -> salary descending -> name ascending

        List<Employee> sortedEmployee = employees.stream().sorted(Comparator.comparing(Employee::getDepartment).thenComparing(Employee::getSalary,Comparator.reverseOrder()).thenComparing(Employee::getName)).toList();
        System.out.println("SortedEmployee: "+ sortedEmployee);

        //Comparator chaining (thenComparing) — Most Asked
        // 1. Sort employees by department, then name

       List<Employee> sortEmployeeDept = employees.stream().sorted(Comparator.comparing(Employee::getDepartment).thenComparing(Employee::getName)).toList();
        System.out.println("SortEmployeeDept: "+ sortEmployeeDept);


        // sort employee by salary then age
        List<Employee> sortEmployeeSalary = employees.stream().sorted(Comparator.comparing(Employee::getSalary).thenComparing(Employee::getAge)).toList();
        System.out.println("SortEmployeeSalaryAge: "+ sortEmployeeSalary);

        // Sort employees by salary descending, then name ascending

        List<Employee> result = employees.stream()
                .sorted(Comparator.comparing(Employee::getSalary).reversed()
                        .thenComparing(Employee::getName)).toList();
        System.out.println("Result: " + result);

        // 4. Sort employees by department,
// then salary descending,
// then age ascending
        List<Employee>  result2 = employees.stream().sorted(Comparator.comparing(Employee::getDepartment).thenComparing(Employee::getSalary, Comparator.reverseOrder()).thenComparing(Employee::getAge)).toList();
        System.out.println("Result2: "+ result2);

        /// 5. Sort employees by name length,
        //// then alphabetically
//        List<Employee> result3 =employees.stream().sorted(Comparator.comparingInt(e -> e.getName().length()).thenComparing(e -> e.ge)).toList();
//        System.out.println("Result3: "+ result3);

        //// 6. Sort employees by age,
        //// then department,
        //// then salary

        List<Employee> result3  = employees.stream().sorted(Comparator.comparing(Employee::getAge)
                .thenComparing(Employee::getDepartment)
                .thenComparing(Employee::getSalary)).toList();

        System.out.println("Result3: "+ result3);

        //// 7. Sort employees by department descending,
        //// then salary descending

        List<Employee> result4 = employees.stream().sorted(Comparator.comparing(Employee::getDepartment, Comparator.reverseOrder()).thenComparing(Employee::getSalary,Comparator.reverseOrder())).toList();
        System.out.println("result4: " + result4);

        // 8  Sort employees by first character of name,
        //// then age
//
//        List<Employee> result5 = employees.stream().sorted(Comparator.comparing(emp -> emp.getName().charAt(0)).thenComparing(Employee::getAge)).toList();
//        System.out.println("Result5: "+ result5);

        //9 Sort employees by salary differenc from 7000

//        List<Employee> list = employees.stream().sorted(Comparator.comparingDouble(epm -> Math.abs(youngestITEmployee.getSalary() - 70000)).thenComparing(Employee::getName)).toList();
//        System.out.println(list);


        // Sort employee by even /odd age, then salary
//        List<Employee> result5 = employees.stream().sorted(Comparator.comparingInt(
//                emp -> emp.getAge() % 2).thenComparing(Employee::getSalary)).toList();


        // 11. Collect employee names into list, then reverse

        //collectingAndThen() Questions — Very Important

        List<String> reversedNames = employees.stream().map(Employee::getName).collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
            Collections.reverse(list);
            return  list;
        }
        ));
        System.out.println("ReversedName: " + reversedNames);

        //12. Collect names, then make immutable
        List<String> immutanleNames = employees.stream()
                .map(Employee::getName).collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        Collections::unmodifiableList
                ));

        System.out.println("Immutable List: "+ immutanleNames);

        //13. Find max salary employee, then return only name

        String highestSalaryEmp = employees.stream().collect(Collectors.collectingAndThen(
                Collectors.maxBy(Comparator.comparing(Employee::getSalary)),
                opt -> opt.map(Employee::getName).orElse(null)
        ));

        System.out.println("HighestSalary: "+ highestSalaryEmp);

        //// 14. Group by department, then make result immutable
        Map<String, List<Employee>> immutableDept = employees.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.groupingBy(Employee::getDepartment),
                        Collections::unmodifiableMap
                ));

        System.out.println("ImmutableMap: "+ immutableDept);

        //// 15. Collect salaries, then sort descending

        List<Double> collectSalaries = employees.stream().map(Employee::getSalary).collect(Collectors.collectingAndThen(
                Collectors.toList(), list -> {
                    list.sort(Comparator.reverseOrder());
                    return  list;
                }
        ));
        System.out.println("CollectSalaries: "+ collectSalaries);

        //// 16. Group by department,
        //// then return only department names
        Set<String> departmentName = employees.stream().collect(Collectors.collectingAndThen(
                Collectors.groupingBy(Employee::getDepartment),
                Map::keySet
        ));

        System.out.println("DepartmentName: "+ departmentName);

        /// // 17. Collect employees, then remove first element
        List<Employee> employeeWithoutList = employees.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> {
                            if(!list.isEmpty()){
                                list.remove(0);
                            }
                            return list;
                        }
                ));

        System.out.println("EmployeeWithoutList: "+employeeWithoutList);


        // 18. Find oldest employee, then extract age

        Integer oldestAge = employees.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.maxBy(
                                Comparator.comparing(Employee::getAge)),
                        opt -> opt.map(Employee::getAge)
                                .orElse(0)
                ));

        System.out.println("OldestAge: "+ oldestAge);

        //// 19. Find youngest employee in IT,
        //// then return name
        String youngestITEmployeeName = employees.stream()
                .filter(emp -> "IT".equals(emp.getDepartment()))
                .collect(Collectors.collectingAndThen(
                        Collectors.minBy(
                                Comparator.comparing(Employee::getAge)),
                        opt -> opt.map(Employee::getName)
                                .orElse(null)
                ));

        System.out.println("YoungestITEmployeeName: "+ youngestITEmployeeName);

//        / 20. Collect names,
// then join into uppercase string
        String names2 = employees.stream()
                .map(Employee::getName)
                .collect(Collectors.collectingAndThen(
                        Collectors.joining(", "),
                        String::toUpperCase
                ));

        System.out.println("Name: " + names2);


        //// 22. Get name then append department

        Function<Employee, String>  nameWithDepartment = Employee::getName;

        Function<String,String> appendByDepartment=name -> name + " EMPLOYEE";

        List<String> result52 = employees.stream().map(nameWithDepartment.andThen(appendByDepartment)).toList();

        System.out.println("Result52: " + result52 );



        //// 21. Trim employee name then convert to uppercase
        //Function chaining (andThen) Questions
        Function<String, String> trimThenUpperCase = ((Function<String, String>) String::trim).andThen(String::toUpperCase);

        List<String> result51 = employees.stream().map(Employee::getName).map(trimThenUpperCase).toList();
        System.out.println("Result51: "+ result51);














    }
}

