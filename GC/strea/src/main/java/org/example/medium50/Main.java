package org.example.medium50;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    static void main() {

        // Write a Program to find the sum of all elements in a list using java stream
        List<Integer> numbers = Arrays.asList(1,2,3,4,5,6);
        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
        System.out.println("Sum of all Elements: "+ sum);

        //Given a list of integers, write a program to find and print the maximum element using Java Stream API
        int max = numbers.stream().max(Integer::compareTo).orElseThrow();
        System.out.println("Max elements: "+ max);

        // Write a program to filter out all the even numbers from a list using Java Stream API

        List<Integer> evenNumber = numbers.stream().filter(n -> n % 2 == 0).collect(Collectors.toList());
        System.out.println("Even Number: "+ evenNumber);

        //Given a list of strings, write a program to count the number of strings containing a specific character ‘a’ using Java Stream API.

        List<String> strings = Arrays.asList("apple", "banana", "orange", "grape");
        char searchChar = 'a';
        long count = strings.stream().filter(str -> str.contains(String.valueOf(searchChar))).count();
        System.out.println("Number of String Containing: "+ searchChar + ":" +count);

        //Write a program to convert a list of strings to uppercase using Java Stream API.

        List<String> upperCase = strings.stream().map(String::toUpperCase).collect(Collectors.toList());
        System.out.println("UpperCase string: "+ upperCase);

        // Given a list of integers, write a program to calculate the average of all the numbers using Java Stream API.

        double average = numbers.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        System.out.println("Average: "+ average);

        // Write a program to sort a list of strings in alphabetical order using Java Stream API.

        List<String> sortedString = strings.stream().sorted().collect(Collectors.toList());
        System.out.println("Sorted String: "+ sortedString);

        // Given a list of strings, write a program to concatenate all the strings using Java Stream API.

        String cocate = strings.stream().collect(Collectors.joining());
        System.out.println("Contact: "+ cocate);

        // Write a program to find the longest string in a list of strings using Java Stream API.

       String longestString = strings.stream().max(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("Longest String: "+ longestString);

//        Given a list of integers, write a program to find and print the second largest number using Java Stream API.

        Optional<Integer> secondLargest = numbers.stream()
                .sorted((num1, num2) -> num2 - num1).skip(1).findFirst();
        System.out.println("Second Largest Number: " + (secondLargest.isPresent() ? secondLargest.get(): "N/A"));

//        Write a program to remove all the duplicate elements from a list using Java Stream API.
        List<Integer> numbers2 = Arrays.asList(1, 2, 3, 4, 2, 5, 6, 3, 7, 8, 1);
        List<Integer> uniqueNumbers = numbers2.stream().distinct().collect(Collectors.toList());
        System.out.println("Original List: "+ numbers2);
        System.out.println("List with duplicate removed: "+ uniqueNumbers);

//        Given a list of strings, write a program to find and print the shortest string using Java Stream API.

        String shortestString = strings.stream().min(Comparator.comparingInt(String::length)).orElse(null);
        System.out.println("Shortest String: "+ shortestString);

        // Write a program to convert a list of integers to a list of their squares using Java Stream API.
        List<Integer> squares = numbers.stream().map(n -> n *n).collect(Collectors.toList());

        System.out.println("List of Squares: " + squares);

        //Given a list of strings, write a program to find and print the strings starting with a specific prefix ‘a’ using Java Stream API.

        String prefix = "a";
        List<String> stringWithPrefix = strings.stream()
                .filter(s -> s.startsWith(prefix)).collect(Collectors.toList());
        System.out.println("StringWithPrefix: "+ stringWithPrefix);

//        Write a program to find the product of all elements in a list of integers using Java Stream API.

        int product = numbers.stream().reduce(1, (a, b) -> a * b);
        System.out.println("Product of all elements: "+ product);

        // Given a list of integers, write a program to find and print the prime numbers using Java Stream API.

//        List<Integer> primes = numbers.stream().filter(Main::isPrime).collect(Collectors.toList());
//        System.out.println("Prime Number: "+ primes);
//
//        private static boolean isPrime(int n){
//            if(n <= 1) return false;
//            for(int i = 2;i<=Math.sqrt(n);i++){
//                if(n % i ==0){
//                    return false;
//                }
//            }
//            return true;
//        }


//        Write a program to check if a list of strings contains a specific string using Java Stream API.

        String target = "banana";
        boolean containsString = strings.stream().anyMatch(s -> s.equals(target));
        System.out.println("List contains string: " + target + ": " + containsString);

        //18. Given a list of strings, write a program to find and print the strings with length greater than a specified value 5 using Java Stream API.
        int minLength = 5;
        List<String> longString = strings.stream()
                .filter(s -> s.length() > minLength).collect(Collectors.toList());

        // . Write a program to filter out all the elements divisible by 3 and 5 from a list of integers using Java Stream API.
        List<Integer> numbers3 = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15,15,2);
        List<Integer> divisibleby3adn5 = numbers3.stream()
                .filter(n -> n % 3 == 0 && n % 5 ==0).collect(Collectors.toList());

        System.out.println("Number divisible by 3 and 5: " + divisibleby3adn5);

//        Given a list of strings, write a program to find and print the strings with the maximum length using Java Stream API.
        Optional<String> maxLengthString = strings.stream()
                .max(Comparator.comparingInt(String::length));
        maxLengthString.ifPresent(s -> System.out.println("String with maximum: "+ s));

        //  Write a program to reverse a list of strings using Java Stream API.
        Collections.reverse(strings);
        System.out.println("Reversed list: "+ strings);

        //Given a list of integers, write a program to find and print the distinct odd numbers using Java Stream API.

        List<Integer> distictOdd = numbers3.stream().filter(n -> n % 2 != 0).distinct()
                .collect(Collectors.toList());
        System.out.println("Distinct odd : "+ distictOdd);

//        Write a program to remove all null values from a list of strings using Java Stream API.
        List<String> strings1 = Arrays.asList("apple", null, "banana", null, "kiwi", "orange", null, "pear");

        List<String> nonNull = strings1.stream()
                .filter(s -> s != null)
                .collect(Collectors.toList());

        System.out.println("List with null value: " +  nonNull);

        //  Given a list of integers, write a program to find and print the sum of all odd numbers using Java Stream API.

        int sumofOddNum = numbers3.stream()
                .filter(n -> n % 2 != 0)
                .mapToInt(Integer::intValue).sum();
        System.out.println("Sum of Odd number:" + sumofOddNum);

//        Write a program to find the intersection of two lists of strings using Java Stream API.

        List<String> intrection = strings.stream().filter(strings1::contains).collect(Collectors.toList());
        System.out.println("Intersection of lists: "+ intrection);

        //  Given a list of strings, write a program to find and print the strings containing only vowels using Java Stream API.
//
//        List<String> vowelString = strings1.stream().filter(s -> s.matches("[aeiouAEIOU]+")).collect(Collectors.toList());
//        System.out.println("VowelString: " + vowelString);

        // WWrite a program to convert a list of strings to a comma-separated string using Java Stream API.

        String commaSep = strings1.stream().collect(Collectors.joining(", "));
        System.out.println("Comma-Spearated: "+ commaSep);

        /// Given a list of integers, write a program to find and print the index of the first occurrence of a specific number using Java Stream API.

        int targetNu = 2;
        int index =numbers.indexOf(targetNu);
        System.out.println("Index of "+ targetNu + ": "+ index);

//        . Write a program to find the union of two lists of integers using Java Stream API.

        List<Integer> list1 = Arrays.asList(1,2,3,4,5);
        List<Integer> list2 = Arrays.asList(4,5,6,7,8);

        List<Integer> union = Stream.concat(list1.stream(), list2.stream()).distinct().collect(Collectors.toList());
        System.out.println("Union of Lists: "+ union);

        //Given a list of strings, write a program to find and print the strings containing duplicate characters using Java Stream API.

        List<String> strings2 = Arrays.asList("apple", "banana", "kiwi", "orange", "pear", "strawberry", "watermelon");
        List<String> duplicateString =  strings2.stream().filter(s -> s.length() != s.chars().distinct().count()).collect(Collectors.toList());
        System.out.println("Containing duplicate Characters: "+ duplicateString);

        // Write  a program to check if all elements in a list of Strings are of the same length using java stream api
        boolean sameLength = strings.stream().map(String::length).distinct().count()==1;
        System.out.println("All elements have the same length: " + sameLength);

        //Given a list of integers, write a program to find and print the difference between the maximum and minimum numbers using Java Stream API.

        OptionalInt max1 = numbers.stream().mapToInt(Integer::intValue).max();
        OptionalInt min = numbers.stream().mapToInt(Integer::intValue).min();
        int difference = max1.getAsInt() - min.getAsInt();
        System.out.println("Difference between maximum and minimum numbers: " + difference);

        // Write a program to find the frequncy of each elemnet in a list of integers using java stream api

        Map<Integer, Long> frequencyMap = numbers3.stream().collect(Collectors.groupingBy(i -> i, Collectors.counting()));
        System.out.println("Frequency map: "+ frequencyMap);

        // Write a program to check if a list of strings is palindrome using Java Stream API.

        boolean isPalindrome = strings2.stream().skip(strings2.size()/ 2).allMatch(s -> s.equals(strings2.get(strings2.size() -1 - strings2.indexOf(s))));
        System.out.println("Is the List a  plaindrome: "+ isPalindrome);

        // Write a program to remove all non-numeric character from a list of string using java stream api
        List<String> strings5 = Arrays.asList("a1b2c3", "1a2b3c", "123abc");

        List<String> numericOnly = strings5.stream().map(s -> s.replaceAll("\\D", "")).collect(Collectors.toList());

        System.out.println("Numeric Only: "+ numericOnly);

        //Given a list of strings, write a program to find and print the strings containing only digits using Java Stream API.

        List<String> strings6 = Arrays.asList("123", "abc", "456", "789", "def");

        List<String> digitOnlyDigit = strings6.stream().filter(s -> s.matches("\\d+")).collect(Collectors.toList());

        System.out.println("String containing: "+ digitOnlyDigit);









    }
}
