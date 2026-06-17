package MidGCSTREAM;


import java.util.*;
import java.util.function.Predicate;
import java.util.stream.*;
public class MedianStream
{
    public static void main(String[] args) {

        List<Integer> number = List.of(1,2,4,5,6,7,8,9,10,2);
        List<String> names = List.of("Alice", "Bob","Annie","Alex","Charlie", "Stream API");
        String input= "aabbcde";

        List<Integer> helper = number.stream().filter(n -> n % 2 == 0).collect(Collectors.toList());
        System.out.println(helper);

        // find maximium in List
        int maximum = number.stream().max(Integer::compare).orElse(0);
        System.out.println(maximum);

        //Sort a List in descending order
        List<Integer> sd = number.stream().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        System.out.println(sd);

        // Count String with Specific Prefix start with A

        long count =names.stream().filter(s -> s.startsWith("A")).count();
        System.out.println(count);

        // Find first Non-Repeated Character in a String
        Optional<Character> fnr = input.chars().mapToObj(c -> (char) c)
                .filter(c -> input.indexOf(c) == input.lastIndexOf(c)).findFirst();
        System.out.println(fnr.orElse(null));

        // Convert All String in a List to uppercase
        List<String> upper = names.stream().map(String::toUpperCase).collect(Collectors.toList());
        System.out.println(upper);

        // Sum of Number in a List

        // int sum = number.stream().mapToInt(Integer::intValue).sum();
        int sum = number.stream().reduce(0, Integer::sum);
        System.out.println(sum);
        // Check if any String match a condition

        boolean canCheck = names.stream().anyMatch(s -> s.contains("API"));
        System.out.println(canCheck);

        // Find Duplicate Element in a List

        Set<Integer> unique = new HashSet<>();
        Set<Integer> duplicate = number.stream().filter(n -> !unique.add(n)).collect(Collectors.toSet());
        System.out.println(duplicate);

        // Group String by Length
        Map<Integer, List<String>> group = names.stream().collect(Collectors.groupingBy(String::length));
        System.out.println(group);

        // Flatten a List of Lists

        List<List<Integer>> listofLists = List.of(
                Arrays.asList(1,2,3),
                Arrays.asList(4,5),
                Arrays.asList(6,7,8,9)
        );

        List<Integer> fl = listofLists.stream().flatMap(List::stream).collect(Collectors.toList());
        System.out.println(fl);

        // Concatenate String
        // Concatenate All String in a list into a Single string
        String concate = names.stream().reduce("", (s1, s2) -> s1 + " "+ s2).trim();
        System.out.println(concate);

        // Find the Longest String

        String Longestee = names.stream().reduce((w1, w2) -> w1.length() > w2.length() ? w1 : w2).orElse(null);
        System.out.println(Longestee);

        // Count Frequency Of Character in a String
        Map<Character, Long> fre = input.chars().mapToObj(c -> (char) c).collect(Collectors.groupingBy(c -> c,Collectors.counting()));
        System.out.println(fre);

        // Parallel Stream to Compute Sum

        int sum1 = number.parallelStream().mapToInt(Integer::intValue).sum();
        System.out.println(sum1);

        // Create Custome Collector

        String joined =names.stream().collect(Collectors.joining(", "));
        System.out.println(joined);

        // Calculate Average Numbers
        double average = number.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        System.out.println(average);

        // Collect Map from List
        // Conver a List of String into a map with the string as the key and its length as the value

        Map<String, Integer> wordLengthMap = names.stream().collect(Collectors.toMap(word -> word, String::length));
        System.out.println(wordLengthMap);

        // Firs Repeating Character

        Set<Character> seen = new HashSet<>();
        Character result = input.chars().mapToObj(c -> (char) c).filter(c -> !seen.add(c)).findFirst().orElse(null);
        System.out.println(result);

        //Remove  Null Value

        List<String> words  = Arrays.asList("Java", null , "Stream", null , "API");

        List<String> nonNullWords = words.stream().filter(Objects::nonNull).collect(Collectors.toList());
        System.out.println(nonNullWords);

        // Calculate Average Number

        double average1 = number.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        System.out.println(average1);

        // Collect Map from List
        Map<String, Integer> wordLengthMap1 = names.stream().collect(Collectors.toMap(word -> word, String::length));
        System.out.println(wordLengthMap1);

        // Partition Number into Even and Odd

        Map<Boolean, List<Integer>> partitioned = number.stream().collect(Collectors.partitioningBy(n -> n % 2 ==0));
        System.out.println(partitioned);

        // find Nth largest Element in a Last
        // Find the 3rd largest element in list
        int LargestElement = number.stream().sorted(Comparator.reverseOrder()).skip(2).findFirst().orElseThrow();
        System.out.println(LargestElement);

        //find all Strings that are palindromes in a list

        List<String> palindr = Arrays.asList("radar", "level","world", "java");
       List<String> result3 = palindr.stream().filter(w -> w.equals(new StringBuilder(w).reverse().toString())).collect(Collectors.toList());

        System.out.println(result3);

        /// Reverse Each String a List

        List<String> reverseWords = names.stream().map(w -> new StringBuilder(w).reverse().toString()).collect(Collectors.toList());
        System.out.println(reverseWords);

        // Give a Map, Filter entries with values greate than 10 and collect  key into a list
        Map<String, Integer> map = Map.of("A", 5, "B", 15, "C", 10, "D", 20);
        List<String> keys = map.entrySet().stream().filter(entry -> entry.getValue() > 10).map(Map.Entry::getKey).collect(Collectors.toList());
        System.out.println(keys);

        //Remove duplicate without Collectors

        List<Integer> dupl = number.stream().distinct().toList();
        System.out.println(dupl);

        // find the most frequence Character in a String
       char freq = input.chars().mapToObj(c -> (char) c).collect(Collectors.groupingBy(c -> c, Collectors.counting())).entrySet().stream()
                .max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElseThrow();

        System.out.println(freq);

        // Find commone Element between two lists

        List<Integer> list1 = List.of(1,2,3,4,5);
        List<Integer> list2 = List.of(3,4,5,6,7);
        List<Integer> common = list1.stream().filter(list2::contains).collect(Collectors.toList());
        System.out.println(common);

        // find the sum of Squares of Even Numbers
       int sq = number.stream().filter(n ->n % 2 ==0).mapToInt(n -> n * n).sum();
        System.out.println(sq);

        // Partition String by palindrome
        Map<Boolean , List<String>> partitoned = palindr.stream().collect(Collectors.partitioningBy(w -> w.equals(new StringBuilder(w).reverse().toString())));
        System.out.println(partitoned);

        //Skip the first 3 element and limit the result to the next 2

        List<Integer> result2 = number.stream()
                .skip(3).limit(2).collect(Collectors.toList());
        System.out.println(result2);

        //Find the longest word in a sentence  using stream

        String sentence = "Java Stream API is very powerful";
        String longestWord = Arrays.stream(sentence.split(" ")).max(Comparator.comparingInt(String::length)).orElse(null);
        System.out.println(longestWord);

        // Compute Cartesian Product of Two Lists

        List<String> cartesianProd = list1.stream().flatMap(i -> list2.stream().map(j -> "(" + i + "," + j + ")")).collect(Collectors.toList());
        System.out.println(cartesianProd);

//        //Find Top N Highest Scoring Students
//        // from a list of Studetns, Find the top 3 by score
//
//        class Student{
//            String name;
//            int score;
//            Student(String name, int score) {
//                this.name = name;
//                this.score = score;
//            }
//        }
//
//        List<Student> students = Arrays.asList(
//                new Student("Alice", 85),
//                new Student("Bob", 92),
//                new Student("Raj", 88),
//                new Student("Dave", 78)
//        );
//
//        List<String> topStudent = students.stream().sorted(Comparator.comparingInt((String s) -> s.score).reversed().limit(3).map(s -> s.name).collect(Collectors.toList());
//        System.out.println(topStudent);

        // Group a list of String by their first Character.

        Map<Character, List<String>> grouped = names.stream().collect(Collectors.groupingBy(w -> w.charAt(0)));
        System.out.println(grouped);

        // Custom Reduce to Concatenate String
        // Concatenate String in reverse Order using reduce
        List<String> concat = List.of("Stream", "API", "is", "awesome");
        String ConcatRedu = concat.stream().reduce((w1 , w2) ->  w2 + " " + w1).orElse("");
        System.out.println(ConcatRedu);

        //find median of a list
        // find a median of a list of Integer
        List<Integer> sorted = number.stream().sorted().collect(Collectors.toList());

        double median = (sorted.size() % 2 ==0) ? (sorted.get(sorted.size() / 2  -1) + sorted.get(sorted.size() / 2)) / 2.0 : sorted.get(sorted.size() / 2);

        System.out.println(median);


        // Collect Nested Map bt Groupinng
        // Group Employees by department and then by age
        class  Employee{
            String name, department;
            int age;
            Employee(String name, String department, int age){
                this.name = name;
                this.department = department;
                this.age=age;
            }
        }

        List<Employee> employees = Arrays.asList(
                new Employee("Alice", "HR", 25),
                new Employee("Bob", "IT", 30),
                new Employee("Charlie", "HR", 30),
                new Employee("Dave","IT", 25)
        );

        Map<String, Map<Integer, List<String>>>  grouped23 =employees.stream().collect(Collectors.groupingBy(e ->e.department, Collectors.groupingBy(e ->e.age, Collectors.mapping(e -> e.name, Collectors.toList())
        )));
        System.out.println(grouped23);

//         Detect ccycle in a list of parent-child relationship
        class Node{
            int id, parentId;
            Node(int id, int parentId){
                this.id=id;
                this.parentId = parentId;
            }
        }

        List<Node> nodes = Arrays.asList(new Node(1, 2), new Node(2, 1), new Node(3,2),new Node(4,3), new Node(5,4), new Node(2,5));

        boolean hasCycle = nodes.stream().anyMatch(node -> nodes.stream().filter(n -> n.id == node.parentId).anyMatch(n -> n.id == node.id));
        System.out.println(hasCycle);

        // Find the word with maximum vowels

        String wordWithMost = names.stream().max(Comparator.comparingInt(word -> (int) word.chars().filter(c -> "aeiou".indexOf(c) != -1).count())).orElse(null);
        System.out.println(wordWithMost);

        // Compute Running Sum
        // Compute The running sum of a list of integer

        List<Integer> runningSum = IntStream.range(0, number.size()).mapToObj(i -> number.subList(0, i +1).stream().mapToInt(Integer::intValue).sum()).collect(Collectors.toList());
        System.out.println(runningSum);

        // Generate Fibonacci Sequence Using Stream
        int fib = 10;
        List<Integer> fibonacci = Stream.iterate(new int[]{0,1}, arr -> new int[]{arr[1], arr[0] + arr[1]}).limit(fib).map(arr -> arr[0]).collect(Collectors.toList());
        System.out.println(fibonacci);

        // find Employess with Highest Salary in Each department
        // from a list of employees, find the highest paid employee in each department

        class  Employee1{
            String name, department;
            double salary;
            Employee1(String name, String department, double salary){
                this.name = name;
                this.department = department;
                this.salary = salary;

            }
        }
        List<Employee1> employee2s = Arrays.asList(
                new Employee1("Alice", "HR", 50000),
                new Employee1("Bob", "IT", 80000),
                new Employee1("Charlie", "IT",75000),
                new Employee1("Dave", "HR", 60000),
                new Employee1("Eve", "Finanace", 70000)
        );

        Map<String, Employee1> highestPaid = employee2s.stream().collect(Collectors.groupingBy(e -> e.department, Collectors.collectingAndThen(Collectors.maxBy(Comparator.comparingDouble(e -> e.salary)),Optional::get)));
        System.out.println(highestPaid);

        // Group Words by Length and Sort  Them

        // Group words by their length and sort each group alpha
        Map<Integer, List<String>> groupedAndSorted = names.stream().collect(Collectors.groupingBy(String::length, Collectors.collectingAndThen(Collectors.toList(), list -> list.stream().sorted().collect(Collectors.toList()))));
        System.out.println(groupedAndSorted);

        // Calculate the Product of All number

        int product = number.stream().reduce(1, (a,b) -> a *b);
        System.out.println(product);

        // Detect Anagrams in a List
        List<String> wordsss = Arrays.asList("listen", "silent", "enlist", "google", "below");
        Map<String, List<String>> anagram = wordsss.stream().collect(Collectors.groupingBy(word -> word.chars().sorted().mapToObj(c -> String.valueOf((char) c)).collect(Collectors.joining())));
        System.out.println(anagram);


        // Find all non-repeating characters in a String
        List<Character> nonRepeating = input.chars().mapToObj(c -> (char) c).filter(c -> input.chars().filter(ch -> ch==c).count()==1).collect(Collectors.toList());
        System.out.println(nonRepeating);

        // Count the Frequency of each Character in a String

        String input3 = "success";
        Map<Character,Long> fre2 = input3.chars().mapToObj(c -> (char) c).collect(Collectors.groupingBy(c -> c, Collectors.counting()));
        System.out.println(fre2);


        // Flatten a Nested List

        List<List<Integer>> nestedList = Arrays.asList(
                Arrays.asList(1,2,3),
                Arrays.asList(4,5),
                Arrays.asList(6,7,8,9)
        );

        List<Integer> flatList = nestedList.stream().flatMap(
                List::stream
        ).collect(Collectors.toList());
        System.out.println(flatList);

        // Find a Duplicate Element in s list
        // identify all duplicate Elements in a list

        Set<Integer> duplicates = number.stream().filter(n -> Collections.frequency(number , n) > 1).collect(Collectors.toSet());
        System.out.println(duplicates);


    }
}