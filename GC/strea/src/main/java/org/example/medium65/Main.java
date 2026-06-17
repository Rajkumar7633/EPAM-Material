package org.example.medium65;

import java.util.*;
import java.util.stream.Collectors;

public class Main {


    public static void main(String[]args) {


        List<Integer> numbers = Arrays.asList(1,2,3,4,5,6,2);
        List<String> names = Arrays.asList("Alice","Bob","Anime", "Alex","Charlie");
        String input = "swiss";

        // Filter Even Numbers from a List
        List<Integer> evenNumber = numbers.stream().filter(n -> n % 2 ==0).collect(Collectors.toList());
        System.out.println("Even Numbers: "+ evenNumber);

        // Find Maximum in a List

        int maxElement = numbers.stream().max(Integer::compareTo).orElse(0);
        System.out.println("MAX ELEMENT: "+ maxElement);

        // Sort a List of Integer in descending order;

        List<Integer> reverse = numbers.stream().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        System.out.println("Reverse a List: "+ reverse);

        // Count  String with specific prefix e.g "A"

        long count = names.stream().filter(name -> name.startsWith("A")).count();
        long countnumber = numbers.stream().filter(number -> number.equals(2)).count();
        System.out.println("Count start with 2: " + countnumber);
        System.out.println("Count start with A: "+count);

        // Find First Non-Repeated Character in a String
        Optional<Character> firstNoeRepeated = input.chars().mapToObj(c -> (char) c).filter(c -> input.indexOf(c) == input.lastIndexOf(c)).findFirst();
        System.out.println(firstNoeRepeated.orElse(null));

        // Convert List of String to Uppercase

        List<String> upperCaseNames = names.stream()
                .map(String::toUpperCase).collect(Collectors.toList());
        System.out.println("UpperCase: "+ upperCaseNames);

        // Sum of Numbers in a List
        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
        System.out.println("Sum of Number: "+ sum);

        // Check if any String Match a Condition
        List<String> strings = Arrays.asList("Java", "Stream API", "Lambda");
        boolean containsAPI = strings.stream().anyMatch(s -> s.contains("API"));
        System.out.println("ANY MATCH: " + containsAPI);

        // Find Duplicate Elements in a List
        Set<Integer> unique = new HashSet<>();
        Set<Integer> duplicate = numbers.stream()
                .filter(n -> !unique.add(n)).collect(Collectors.toSet());
        System.out.println("Duplicate: " + duplicate);

        // Group String by Length
        List<String> words = Arrays.asList("Java", "Stream", "API", "Code", "Fun");
        Map<Integer, List<String>> groupedByLength = words.stream()
                .collect(Collectors.groupingBy(String::length));
        System.out.println("Group By Length: "+ groupedByLength);


        // Flatten a List of List
        List<List<Integer>> listoflist = Arrays.asList(
                Arrays.asList(1,2,3),
                Arrays.asList(4,5),
                Arrays.asList(6,7,8,9)
        );

        List<Integer> flattenedList= listoflist.stream()
                .flatMap(List::stream).collect(Collectors.toList());
        System.out.println("Flatten of List: "+ flattenedList);

        // Concatenate all Strings in a List into a single string.
        List<String> words1 = Arrays.asList("Stream", "API", "is", "powerful");
//        String concated = words1.stream().reduce(" ", String::concat).trim();
        String concated = words1.stream().collect(Collectors.joining(" "));
        System.out.println("Concated: "+ concated);

        // find the Longest string in a list

//        String longest = words1.stream().reduce((w1, w2) -> w1.length() > w2.length() ? w1:w2).orElse(null);
        String longest = words1.stream().max(Comparator.comparing(String::length)).orElse(null);
        System.out.println("Longest String: " + longest);

        // Count Frequency of Character in a String

        String input1 = "success is key";

        Map<Character, Long> frequency = input1.chars().mapToObj(c -> (char) c).filter(c -> c != ' ').collect(Collectors.groupingBy(c -> c, Collectors.counting()));
        System.out.println("Frequency: "+ frequency);

        // Parallel Streeam to compute sum
        int sum1 = numbers.stream().mapToInt(Integer::intValue).sum();
        System.out.println("Sum1: "+ sum1);

        // Caluclate Average Numbers
        double average = numbers.stream()
                .mapToInt(Integer::intValue).average().orElse(0.0);

        // Collect Map from list
        Map<String, Integer> wordLengthMap = words.stream()
                .collect(Collectors.toMap(w -> w, String::length));
        System.out.println("wordLengthMap: "+ wordLengthMap);

        // Partition a List of numbers into even and odd
        Map<Boolean, List<Integer>> partitioned = numbers.stream()
                .collect(Collectors.partitioningBy(n -> n % 2 ==0));
        System.out.println("PArtitioned: "+ partitioned);

        // Find the 3rd largest element in a List
        List<Integer> numbers2 = Arrays.asList(10, 20, 50, 40, 30);
        int nthLargest = numbers2.stream()
                .sorted(Comparator.reverseOrder())
                .skip(2)
                .findFirst()
                .orElseThrow();
        System.out.println("NthLargest: "+ nthLargest);

        // Find All Palindromic Strings

        List<String > palin = Arrays.asList("radar", "level", "world", "java");
        List<String > palindrome = palin.stream().filter(w -> w.equals(new StringBuilder(w).reverse().toString())).collect(Collectors.toList());
        System.out.println("Palindromer: "+ palindrome);

        // Reverse  Each String in a List
        List<String> reverseWords = words.stream().map(w -> new StringBuilder(w).reverse().toString()).collect(Collectors.toList());
        System.out.println("ReverseWords: "+ reverseWords);

        // Remvoe Duplicate With Collectors
        List<Integer> dupl = Arrays.asList(1,2,3,2,4,3,5);
        List<Integer> uniqueN = dupl.stream()
                .distinct()
                .collect(Collectors.toList());
        System.out.println("UniqueNumber: "+ uniqueN);

        // find the most Frequenct Character in a String

        char mostFrequent = input.chars().mapToObj(c -> (char)c).collect(Collectors.groupingBy(c -> c, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElseThrow();
        System.out.println("Most Frequent: "+ mostFrequent);

        // Find common Elements Between two lists

        List<Integer> list1 = Arrays.asList(1,2,3,4,5);
        List<Integer> list2 = Arrays.asList(3,4,5,6,7);
        List<Integer> common = list1.stream().filter(list2::contains).collect(Collectors.toList());
        System.out.println("Common: "+  common);

        // Find the Sum of Squares of Even Numbers

        int sumOfSquares = numbers.stream().filter(n -> n % 2 ==0).mapToInt(n -> n * n).sum();
        System.out.println("Sum of Squares: " + sumOfSquares);

        // Skip and Limit Elements

        List<Integer> result = numbers.stream()
                .skip(3)
                .limit(2)
                .collect(Collectors.toList());
        System.out.println("Result: " +result);

        // find the Longest Word form a Sentence

        String sentences = "Java Stream API is very powerful";
        String longestWord = Arrays.stream(sentences.split(" "))
                .max(Comparator.comparingInt(String::length)).orElse(null);

        System.out.println("Longest Word: "+ longestWord);

        //Find Top N Highest Scoring Students
        //Question: From a list of students, find the top 3 by score.

        class Student{
            String name;
            int score;
            Student(String name, int score){
                this.name = name;
                this.score = score;
            }
        }

        List<Student> students = Arrays.asList(
                new Student("Alice", 85),
                new Student("Bob", 92),
                new Student("Charlie", 88),
                new Student("Raj", 89),
                new Student("Eve", 91)
        );

        List<String> topStudents = students.stream()
                .sorted(Comparator.comparingInt((Student s) -> s.score).reversed()).limit(3)
                .map(s -> s.name).collect(Collectors.toList());
        System.out.println("TopStudents: "+ topStudents);

        // Group by First Character
        //Question: Group a list of strings by their first character.

        List<String> words2 = Arrays.asList("apple", "banana", "avocado", "blueberry", "cherry");
        Map<Character, List<String>> groupedByFirstChar = words2.stream().collect(Collectors.groupingBy(w -> w.charAt(0)));
        System.out.println("words2: "+ words2);




    }
}
