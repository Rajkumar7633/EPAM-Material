package org.example.medium100;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Pratice {


    public static void main(String[]args) {


        List<Integer> numbers = List.of(1,2,3,4,5);
        List<String> words = List.of("hello", "world");
        int number = 12345;


//        Find the Sum of All Elements in a List
        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
        int sum1 = numbers.stream().reduce(0,(a ,b) -> a + b);
        System.out.println("SUM: "+ sum);
        System.out.println("SUM: "+ sum1);

        // find the product of all element in a List
        int product = numbers.stream().reduce(1,(a, b)-> a * b);
        System.out.println("MULTIPLY: "+ product);

        // Find the Average of All Elements in a List

        double average = numbers.stream().mapToInt(Integer::intValue).average().orElse(0);
        System.out.println("AVERAGE: " + average);

        // Find the Maximum Element in a List
        int max = numbers.stream().max(Integer::compareTo).orElse(0);
        System.out.println("MAX: "+ max);

        // Find the Minimum Element in a List

        int min = numbers.stream().min(Integer::compareTo).orElse(0);
        System.out.println("MIN: "+ min);

        //Count the number of element in a List

        long Count = numbers.stream().count();

        System.out.println("COUNT: "+ Count);

        //Check if a List Contains a Specific Element
        boolean contains = numbers.stream().anyMatch(n -> n == 3);
        System.out.println("Contains 3 : " + contains);

        //Filter out Even Numbers from a list
        List<Integer> EvenNum = numbers.stream().filter(n -> n % 2==0).collect(Collectors.toList());
        System.out.println("EvenNum: "+ EvenNum);

        //Filter out Odd Numbers from a List

        List<Integer> OddNum = numbers.stream().filter(n -> n % 2 !=0).collect(Collectors.toList());
        System.out.println("OddNum: "+ OddNum);

        // Convert a List of String to UpperCase
        List<String> UpperCase = words.stream().map(String::toUpperCase).collect(Collectors.toList());
        System.out.println("UpperCase Words: "+ UpperCase);

        //Convert a List of Integer to their Squares
        List<String> LowerCase = words.stream().map(String::toLowerCase).collect(Collectors.toList());
        System.out.println("LowerCase Words: "+ LowerCase);

        // Convert a List of  Integer to Their squares
        List<Integer> ListSqu = numbers.stream().map(n -> n *n).collect(Collectors.toList());
        System.out.println("ListSqu: "+ ListSqu);

        //Find the First Element in a List
//        List<Integer> FirstEle = numbers.stream().findFirst().stream().toList();
        int firstEle2 = numbers.stream().findFirst().orElse(0);

        System.out.println("First Element: "+ firstEle2);

        // Find the Last Element in a List
        int lastEle = numbers.stream().reduce((a, b)-> b).orElse(0);
        System.out.println("Last Element: "+ lastEle);

        //Check if All Elements in a List Satisfy a Condition

        boolean allEven = numbers.stream().allMatch(n -> n % 2 == 0);
        System.out.println("All Even: "+ allEven);

        // Check if Any element  in a List Satisfies a Condition

        boolean anyEven = numbers.stream().anyMatch(n -> n % 2 == 0);
        System.out.println("Any Even: "+ anyEven);

        // Remove Duplicate Elements from a List
        List<Integer> uniqueNumbers = numbers.stream()
                .distinct()
                .collect(Collectors.toList());

        System.out.println("Unique Numbers: " + uniqueNumbers);


        // Sort a List of Integer in Ascending Order
        List<Integer> sortNumber = numbers.stream()
                .sorted().collect(Collectors.toList());
        System.out.println("Sorted Number: " + sortNumber);

        // Sort a List of Integer in Descending Order

        List<Integer> SortNuDesc = numbers.stream()
                .sorted(Comparator.reverseOrder()).collect(Collectors.toList());

        System.out.println("Sorted Number (Descending): "+ SortNuDesc);

        // Sort a List of String in Alphabetical Order
        List<String> sortAlpha = words.stream()
                .sorted().collect(Collectors.toList());

        System.out.println("Sorted words: "+ sortAlpha);

        // Sort a List of String by Their Length

        List<String> SortTheirLeng = words.stream()
                .sorted(Comparator.comparingInt(String::length)).collect(Collectors.toList());
        System.out.println("Sorted Words by Length: "+ SortTheirLeng);

        // Intermediate Level Questions
        // Find the Sum of Digits of a Number
        int sum2 = String.valueOf(number).chars().map(Character::getNumericValue).sum();
        System.out.println("Sum of Digits: "+ sum2);

        // Find the Factorial of a Number
        int num = 5;
        int factorial = IntStream.rangeClosed(1, num).reduce(1, (a, b) -> a * b);
        System.out.println("Factorial: "+ factorial);

        // find the second-largest element in a list
        int secondLargest = numbers.stream()
                .sorted(Comparator.reverseOrder())
                .skip(1)
                .findFirst()
                .orElse(0);
        System.out.println("Second Largest: "+ secondLargest);

        // Find the Longest String in a List
        String longest = words.stream()
                .max(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("Longest String: "+ longest);

        // Find the Shortest String in a List
        String shortest = words.stream()
                .min(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("Shortest String: "+ shortest);

        // Group a List of String by Their Length
        Map<Integer,List<String>> groupedByLength = words.stream()
                .collect(Collectors.groupingBy(String::length));
        System.out.println("Groupped by Length: "+ groupedByLength);

        // Group a List of Objects by a Specific Attribute

        class Person{
            String name;
            int age;

            Person(String name, int age){
                this.name = name;
                this.age = age;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public int getAge() {
                return age;
            }

            public void setAge(int age) {
                this.age = age;
            }

            @Override
            public String toString() {
                return name+ " " + age;
            }
        }


        List<Person> people = List.of(
                new Person("Alice", 25),
                new Person("Bob", 30),
                new Person("Raj", 25)
        );
        Map<Integer, List<Person>> groupedByAge = people.stream()
                .collect(Collectors.groupingBy(Person::getAge));
        System.out.println("Grouped By Age: "+ groupedByAge);

        // Partition a List of Integer into Even and Odd Number
        Map<Boolean, List<Integer>> partition = numbers.stream()
                .collect(Collectors.partitioningBy(n -> n % 2 == 0));
        System.out.println("Partitioned: "+ partition);

        // Merge Two Lists into a Single List
        List<Integer> list1 = List.of(1,2,3,4);
        List<Integer> list2 = List.of(3,4,5,6);

        List<Integer> merged = Stream.concat(list1.stream(), list2.stream()).collect(Collectors.toList());
        System.out.println("Merged List: "+ merged);

        // Find the intersection of two lists

        List<Integer> intersection = list1.stream().filter(list2::contains).collect(Collectors.toList());
        System.out.println("Intersection: "+ intersection);

        // Find the Union of Two lists
        List<Integer> union = Stream.concat(list1.stream(), list2.stream()).distinct().collect(Collectors.toList());
        System.out.println("Union: "+ union);

        // Find the Difference Between two lists
        List<Integer> difference = list1.stream()
                .filter(n -> !list2.contains(n)).collect(Collectors.toList());
        System.out.println("Difference: "+ difference);

        // Count the Occurrences of Each Element in a List
        Map<String, Long> wordCount = words.stream().collect(Collectors.groupingBy(s -> s, Collectors.counting()));
        System.out.println("WorcCount: "+ wordCount);

        // Count the Occurrences of Each Character in a String
        String input = "hello world Mr Raj Kumar hello";
        Map<Character, Long> charCount = input.chars().filter(c -> c != ' ').mapToObj(c -> (char) c).collect(Collectors.groupingBy(c -> c , Collectors.counting()));
        System.out.println("Character Count: "+ charCount);

        // Count the Occurrences of Each Word in a String

        Map<String, Long> wordCount2 = Arrays.stream(input.split(" ")).collect(Collectors.groupingBy(s ->s , Collectors.counting()));
        System.out.println("WordCount length: "+ wordCount2);

        // Count the Occurrences of Each vowel in a String
        Map<Character,Long> vowelCount= input.chars().mapToObj(c -> (char) c).filter(c -> "aeiou".contains(String.valueOf(c))).collect(Collectors.groupingBy(c -> c, Collectors.counting()));
        System.out.println("Vowel Counts: "+ vowelCount);

        // Count the occurrence of Each digit in a String
        String input2 = "hello 123 world 456";
        Map<Character, Long> digitCount = input2.chars().mapToObj(c -> (char) c).filter(Character::isDigit).collect(Collectors.groupingBy(c->c, Collectors.counting()));
        System.out.println("DigitCount: "+ digitCount);

        // Reverse a List using Streams

//        List<Integer> reversedd = numbers.stream().collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
//            Collections.reverse(list);
//            return list;
//        }));

        List<Integer> reversedd = new ArrayList<>(numbers);
        Collections.reverse(reversedd);

        System.out.println("Reversed List: " + reversedd);

        // Reverse a String Using Streams
        String inputtt = "hello";
        String rev = inputtt.chars().mapToObj(c -> String.valueOf((char) c)).reduce("", (a,b)->b +a);
        System.out.println("Reversed String: "+ rev);




        // Advanced Level Questions
        // Find the Most Frequent Element in a List

        List<String> AdvacWords = List.of("apple", "banana", "apple", "orange", "banana", "apple");
        String mostFrequent = AdvacWords.stream()
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        System.out.println("Most Frequent: "+ mostFrequent);


        // find the Least Frequent Element in a List
        String leastFrequent =AdvacWords.stream().collect(Collectors.groupingBy(s->s, Collectors.counting())).entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse(null);
        System.out.println("Least Frequent: "+ leastFrequent);


        ///  find the First Non-Repeated Character in a String

        Character firstNonRepeated = inputtt.chars().mapToObj(c -> (char) c).collect(Collectors.groupingBy(c -> c , LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() == 1)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        System.out.println("First Non Repeated Character: " + firstNonRepeated);


        // Find the First Repeated Character in a String

        Character firstRepeated = inputtt.chars()
                .mapToObj(c -> (char) c).collect(Collectors.groupingBy(c ->c, LinkedHashMap::new,Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        System.out.println("First Repeated Character: " + firstRepeated);

        // Check if a String is a Palindrome
        boolean isPalindrome =IntStream.range(0, inputtt.length()/ 2).allMatch(i -> inputtt.charAt(i)== inputtt.charAt(inputtt.length() -1 -i));
        System.out.println("Is Palindrome: "+ isPalindrome);


        // Find All Anagrams of a String from a List

        List<String> Anagramwords = List.of("listen", "silent", "enlist", "google", "inlets");
        String target = "silent";
        List<String> anagrams = Anagramwords.stream()
                        .filter(w -> Arrays.equals(
                                w.chars().sorted().toArray(),
                                target.chars().sorted().toArray()
                        )).collect(Collectors.toList());
        System.out.println("Anagrams: "+ anagrams);

        //Generate the Fibonacci Sequence Using Streams
        Stream.iterate(new int[]{0,1}, fib -> new int[] {fib[1], fib[0] + fib[1]})
                .limit(10).map(fib -> fib[0]).forEach(System.out::println);

        // Flatten a List of Lists into a Single List

        List<List<Integer>> listOfLists = List.of(
                List.of(1, 2, 3),
                List.of(4, 5, 6),
                List.of(7, 8, 9)
        );

        List<Integer> flattened = listOfLists.stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
        System.out.println("Flattened List: "+ flattened);


        // find the sum of all even number in a nested list

        int sum45 = listOfLists.stream().flatMap(List::stream).filter(n -> n %2 == 0).mapToInt(Integer::intValue).sum();
        System.out.println("SumEven: "+sum45);

        // Find the sum of all odd number in a nested list
        int sumodd = listOfLists.stream().flatMap(List::stream).filter(n -> n % 2 !=0).mapToInt(Integer::intValue).sum();
        System.out.println("SumOdd: "+ sumodd);

        // Find the Longest Plaindrome in a List of String

        List<String> LongestPla = List.of("madam", "racecar", "apple", "banana", "level");

        String LongestPalindrome = LongestPla.stream()
                .filter(a -> a.equals(new StringBuilder(a).reverse().toString())).max(Comparator.comparingInt(String::length)).orElse(" ");
        System.out.println("Longest Palindrome: "+ LongestPalindrome);

        //Find the Shortest Plaindrome in a List of String

        String shortestPalindrome  = LongestPla.stream()
                .filter(b -> b.equals(new StringBuilder(b).reverse().toString())).min(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("Shortest Palindrome: "+ shortestPalindrome);

        // Find the Longest Word in a String

        String longestWord = "hello world this is a best";

        String longW = Arrays.stream(longestWord.split(" ")).max(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("Longest Word: "+ longW);

        // Find the Number of Words in a String

        long wordCountnew = Arrays.stream(longestWord.split(" ")).count();
        System.out.println("WordCount: "+ wordCountnew);

        // Remove alll vowel from a String

        String result = input.chars().filter(c -> !"aeiou".contains(String.valueOf((char) c)))
                .mapToObj(c -> String.valueOf((char) c)).collect(Collectors.joining());
        System.out.println("Result: "+ result);

        // Remove all Digits from a String
        String result2 = input2.chars().filter(c -> !Character.isDigit(c)).mapToObj(c -> String.valueOf((char) c))
                .collect(Collectors.joining());
        System.out.println("Result: "+ result2);

        // Extract all Digits from a String and Sum then

        int sumdigit = input2.chars().filter(Character::isDigit).map(Character::getNumericValue).sum();
        System.out.println("sum of Digits: "+ sumdigit);


















    }
}
