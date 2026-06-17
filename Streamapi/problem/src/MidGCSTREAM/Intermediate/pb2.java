package MidGCSTREAM.Intermediate;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class pb2 {

    public static void main(String[] args) {


        List<Integer> numbers = List.of(1, 2, 3, 4, 5);
        List<String> words = List.of("apple", "banana", "kiwi");

        // find the second -largest element in a list
        int secondLargest = numbers.stream().
                sorted(Comparator.reverseOrder()).skip(1).findFirst().orElse(0);
        System.out.println("Second Largest: " + secondLargest);

        // find the Second - Smallest Element in a List
        int secondSmallest = numbers.stream().sorted().skip(1).findFirst().orElse(0);
        System.out.println("Second Smallest: " + secondSmallest);

        // find the longest sTring in a list
        String longest = words.stream().max(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("Longest Word: " + longest);

        // Find the Shortest String in a list
        String shortest = words.stream().min(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("Shortes word: " + shortest);

        //Group a list of String by their Length

        Map<Integer, List<String>> groupedByLength = words.stream().collect(Collectors.groupingBy(String::length));
        System.out.println("Grouped by length: " + groupedByLength);

        // Group a List of Objects by a Specific Attribute

        class Person {
            String name;
            int age;

            Person(String name, int age) {
                this.name = name;
                this.age = age;
            }

            public String getName() {
                return name;
            }

            public int getAge() {
                return age;
            }
        }

        List<Person> people = List.of(
                new Person("Raj", 25),
                new Person("Kamal", 30),
                new Person("Anjali", 35)
        );

        Map<Integer, List<Person>> groupedByAge = people.stream().collect(Collectors.groupingBy(Person::getAge));
        System.out.println("Groupeed By Age: " + groupedByAge);


        // Partition a List of Integers into Even and Odd Numbers

        Map<Boolean, List<Integer>> partitioned = numbers.stream().collect(Collectors.partitioningBy(n -> n % 2 == 0));
        System.out.println("Partitioned : " + partitioned);


        // Merge Two List into a Single List

        List<Integer> list1 = List.of(1, 2, 3);
        List<Integer> list2 = List.of(4, 5, 6);

        List<Integer> merged = Stream.concat(list1.stream(), list2.stream()).collect(Collectors.toList());
        System.out.println("Merged List: " + merged);


        //Fins the intersection of two list

        List<Integer> intresection = list1.stream().filter(list2::contains).collect(Collectors.toList());
        System.out.println("Intersaction: " + intresection);

        // Find the Union of Two Lists

        List<Integer> union = Stream.concat(list1.stream(), list2.stream()).distinct().collect(Collectors.toList());
        System.out.println("Union: " + union);

        // find the difference between two lists

        List<Integer> difference = list1.stream()
                .filter(n -> list2.contains(n))
                .collect(Collectors.toList());

        System.out.println("Difference: " + difference);


        // Count the Occurrences of each Element in a list

        Map<String, Long> wordCounts = words.stream().collect(Collectors.groupingBy(s -> s, Collectors.counting()));
        System.out.println("Word Counts: " + wordCounts);

        // Count the occurrences of each Character in a String

        String input ="hello";
        Map<Character, Long> charCounts = input.chars()
                .mapToObj(c -> (char)c)
                .collect(Collectors.groupingBy(c -> c, Collectors.counting()));
        System.out.println("Character Counts: "+ charCounts);


        // Count the occurrences of Each Word in a String

        String input1 = "hello world hello";
        Map<String, Long> wordCounts1 = Arrays.stream(input1.split(" "))
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()));

        System.out.println("Words Counts: " + wordCounts1);

        // Count the Occurrence Of Each Vowel in a String

        Map<Character, Long> vowelCounts = input1.chars()
                .mapToObj(c -> (char) c)
                .filter(c -> "aeiou".contains(String.valueOf(c)))
                .collect(Collectors.groupingBy(c -> c, Collectors.counting()));

        System.out.println("Vowel Counts: "+ vowelCounts);

        // Count the Occurrences of Each Digit in a String

        String input3 = "hello 123 world 456";

        Map<Character, Long> digitCounts = input3.chars()
                .mapToObj(c -> (char) c)
                .filter(Character::isDigit)
                .collect(Collectors.groupingBy(c -> c, Collectors.counting()));

        System.out.println("Digit Counts: "+ digitCounts);


        // Reverse a List Using Stream

        List<Integer> reversed = numbers.stream().collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
            Collections.reverse(list);
            return  list;
        }));

        System.out.println("Reversed list: "+ reversed);

        // Reversed a String Using Streams
        String input4 = "hello";
        String reversed5 =  input4.chars()
                .mapToObj(c -> String.valueOf((char) c))
                .reduce("", (a,b) -> b + a);

        System.out.println("Reversed String: "+ reversed5);

    }

}
