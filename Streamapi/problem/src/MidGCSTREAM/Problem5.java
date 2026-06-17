package MidGCSTREAM;


import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


public class Problem5 {

    public static void main(String[] args) {

        // find the minimum element in a list
        List<Integer> numbers = List.of(1,2,3,4,5);

        List<String> words = List.of("Raj", "World", "banana");

        int min = numbers.stream().min(Integer::compare).orElse(0);

        System.out.println("MIN: "+ min);

        // Count the Number of elements in a list
        long count = numbers.stream().count();
        System.out.println("Count: "+count);


        // Check if a list contains a specific element
        boolean contains = numbers.stream().anyMatch(n -> n == 3);
        System.out.println("Contains 3 : "+ contains);

        // Filter out Even number from a list

        List<Integer> evenNumbers = numbers.stream().filter(n -> n % 2 == 0).collect(Collectors.toList());
        System.out.println("Even Numbers: "+ evenNumbers);

        //Filter out Odd Number from a list

        List<Integer> oddNumbers = numbers.stream().filter(n -> n % 2 != 0).collect(Collectors.toList());
        System.out.println("Odd Numbers: "+ oddNumbers);

        // Convert a list of string to uppercase

        List<String> upperCaseWord = words.stream().map(String::toUpperCase).collect(Collectors.toList());
        System.out.println("UpperCase Words: "+ upperCaseWord);


        // Convert a list of Integer to their squares

        List<Integer> squares = numbers.stream().map(n -> n * n).collect(Collectors.toList());
        System.out.println("Squares: "+ squares);

        // Find the first element in a list

        int first = numbers.stream().findFirst().orElse(0);
        System.out.println("First Element: "+ first);

        //find the last element in a list

        int last = numbers.stream().reduce((a, b) -> b).orElse(0);
        System.out.println("Last Element: "+ last);

        // Check if all element in a list satisfy a condition

        boolean allEven = numbers.stream().allMatch(n -> n % 2 ==0);
        System.out.println("All Even: "+ allEven);


        // Check if any element in list satisfies condition
        boolean anyEven = numbers.stream().anyMatch(n -> n % 2 == 0);
        System.out.println("Any even: "+ anyEven);


        // Remove Duplicate element from a list


        List<Integer> uniqueNumber = numbers.stream().distinct().collect(Collectors.toList());
        System.out.println("Unique Number: "+ uniqueNumber);

        // Sort a list of Integer in Ascending Order

        List<Integer> sortedNumber = numbers.stream().sorted().collect(Collectors.toList());
        System.out.println("Sorted Number: "+ sortedNumber);

        // Sort a List of Integer in Descending Order

        List<Integer> sortedNumberss = numbers.stream().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        System.out.println("Sorted Number Descending: " + sortedNumber);


        // Sort a list of String in Alphabetical Order

        List<String> sortedWords = words.stream().sorted().collect(Collectors.toList());
        System.out.println("Sorted  Words: "+ sortedWords);

        // sort a List of String by Their Length

        List<String> sortedWords11 = words.stream().sorted(Comparator.comparingInt(String::length)).collect(Collectors.toList());
        System.out.println("Sorted Words by Length: "+ sortedWords11);

    }
}

