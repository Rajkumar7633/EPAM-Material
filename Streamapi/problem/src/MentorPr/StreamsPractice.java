package MentorPr;

import java.util.*;
import java.util.stream.*;
import java.util.function.*;

public class StreamsPractice {

    record Employee(String name, String department, double salary, int age, List<String> skills) {}

    public static void main(String[] args) {
        List<Employee> employees = List.of(
                new Employee("Alice", "Engineering", 120000, 32, List.of("Java", "Kotlin", "AWS")),
                new Employee("Bob", "Engineering", 95000, 28, List.of("Java", "Python")),
                new Employee("Carol", "Marketing", 85000, 35, List.of("SEO", "Analytics", "Python")),
                new Employee("Dave", "Engineering", 110000, 40, List.of("Java", "Go", "Kubernetes")),
                new Employee("Eve", "Marketing", 78000, 26, List.of("SEO", "Content")),
                new Employee("Frank", "Sales", 72000, 30, List.of("CRM", "Negotiation")),
                new Employee("Grace", "Sales", 68000, 24, List.of("CRM", "Analytics")),
                new Employee("Hank", "Engineering", 130000, 45, List.of("Java", "Rust", "AWS", "Kubernetes")),
                new Employee("Ivy", "Sales", 91000, 38, List.of("CRM", "Negotiation", "Analytics")),
                new Employee("Jack", "Marketing", 82000, 29, List.of("SEO", "Content", "Analytics"))
        );

        // 1. Filter + map + sort: Names of engineers earning > 100k, sorted
        List<String> highPaidEngineers =
                employees.stream()
                        .filter(e -> "Engineering".equals(e.department()))
                        .filter(e -> e.salary() > 100_000)
                        .map(Employee::name)
                        .sorted()
                        .toList();
        System.out.println("1. High-paid engineers: " + highPaidEngineers);

        // 2. Grouping by department
        Map<String, List<Employee>> byDept =
                employees.stream()
                        .collect(Collectors.groupingBy(Employee::department));
        System.out.println("\n2. Employees per department:");
        byDept.forEach((dept, emps) ->
                System.out.printf("   %s: %s%n", dept, emps.stream().map(Employee::name).toList()));

        // 3. Average salary per department
        Map<String, Double> avgSalaryByDept =
                employees.stream()
                        .collect(Collectors.groupingBy(
                                Employee::department,
                                Collectors.averagingDouble(Employee::salary)));
        System.out.println("\n3. Avg salary by dept: " + avgSalaryByDept);

        // 4. Partitioning: salary >= 90k vs < 90k
        Map<Boolean, List<String>> partitioned =
                employees.stream()
                        .collect(Collectors.partitioningBy(
                                e -> e.salary() >= 90_000,
                                Collectors.mapping(Employee::name, Collectors.toList())));
        System.out.println("\n4. Salary >= 90k: " + partitioned.get(true));
        System.out.println("   Salary <  90k: " + partitioned.get(false));

        // 5. FlatMap: all unique skills across the company, sorted
        List<String> allSkills =
                employees.stream()
                        .flatMap(e -> e.skills().stream())
                        .distinct()
                        .sorted()
                        .toList();
        System.out.println("\n5. All unique skills: " + allSkills);

        // 6. Skill frequency count
        Map<String, Long> skillFrequency =
                employees.stream()
                        .flatMap(e -> e.skills().stream())
                        .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        System.out.println("\n6. Skill frequency: " + skillFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .toList());

        // 7. Most common skill
        String mostCommonSkill =
                skillFrequency.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey)
                        .orElse("<none>");
        System.out.println("\n7. Most common skill: " + mostCommonSkill);

        // 8. Custom reduction: total salary budget
        double totalBudget =
                employees.stream()
                        .mapToDouble(Employee::salary)
                        .reduce(0.0, Double::sum);
        System.out.println("\n8. Total salary budget: $" + String.format("%,.2f", totalBudget));

        // 9. Statistics summary per department
        System.out.println("\n9. Salary statistics per department:");
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::department,
                        Collectors.summarizingDouble(Employee::salary)))
                .forEach((dept, stats) ->
                        System.out.printf("   %s -> count=%d, min=%,.0f, max=%,.0f, avg=%,.2f%n",
                                dept, stats.getCount(), stats.getMin(), stats.getMax(), stats.getAverage()));


        // 10. Downstream: department -> comma-separated names
        Map<String, String> deptRoster =
                employees.stream()
                        .collect(Collectors.groupingBy(
                                Employee::department,
                                Collectors.mapping(Employee::name, Collectors.joining(", "))));
        System.out.println("\n10. Department rosters: " + deptRoster);

        // 11. Chained: youngest employee per department
        Map<String, Optional<Employee>> youngestPerDept =
                employees.stream()
                        .collect(Collectors.groupingBy(
                                Employee::department,
                                Collectors.minBy(Comparator.comparingInt(Employee::age))));
        System.out.println("\n11. Youngest per dept:");
        youngestPerDept.forEach((dept, emp) ->
                System.out.printf("   %s: %s (age %d)%n", dept, emp.map(Employee::name).orElse("?"), emp.map(Employee::age).orElse(0)));

        // 12. teeing collector: min and max salary in one pass
        var minMax = employees.stream()
                .collect(Collectors.teeing(
                        Collectors.minBy(Comparator.comparingDouble(Employee::salary)),
                        Collectors.maxBy(Comparator.comparingDouble(Employee::salary)),
                        (min, max) -> new Object() {
                            double min() { return min.map(Employee::salary).orElse(0.0); }
                            double max() { return max.map(Employee::salary).orElse(0.0); }
                        }));
        System.out.printf("%n12. Salary range: $%,.0f - $%,.0f%n", minMax.min(), minMax.max());

        // 13. Parallel stream: find employees with overlapping skills with "Alice"
        Set<String> aliceSkills = Set.copyOf(employees.get(0).skills());
        List<String> overlapping =
                employees.parallelStream()
                        .filter(e -> !e.name().equals("Alice"))
                        .filter(e -> e.skills().stream().anyMatch(aliceSkills::contains))
                        .map(Employee::name)
                        .toList();
        System.out.println("\n13. Employees sharing skills with Alice: " + overlapping);

        // 14. Custom collector: build a Map<Department, TreeSet<name>> sorted by name
        Map<String, TreeSet<String>> sortedNamesByDept =
                employees.stream()
                        .collect(Collectors.groupingBy(
                                Employee::department,
                                Collectors.mapping(Employee::name,
                                        Collectors.toCollection(TreeSet::new))));
        System.out.println("\n14. Sorted names by dept: " + sortedNamesByDept);

        // 15. Generate + limit + zip-like: rank employees by salary
        List<Employee> sortedBySalary = employees.stream()
                .sorted(Comparator.comparingDouble(Employee::salary).reversed())
                .toList();
        List<String> ranked = IntStream.range(0, sortedBySalary.size())
                .mapToObj(i -> String.format("%d. %s (%s)",
                        i + 1,
                        sortedBySalary.get(i).name(),
                        String.format("$%,.0f", sortedBySalary.get(i).salary())))
                .toList();
        System.out.println("\n15. Salary ranking:");
        ranked.forEach(r -> System.out.println("   " + r));
    }


}