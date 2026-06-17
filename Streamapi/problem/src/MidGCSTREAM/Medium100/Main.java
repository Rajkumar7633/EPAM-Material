package MidGCSTREAM.Medium100;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Main {

    public static void main(String[] args) {

        List<Integer> numbers = List.of(1,2,3,4,5);
        List<String> words = List.of("hello", "world");

        //Find the Sum of All Elements in a List


        System.out.println("----------------------------Find the Sum of All Elements in a List-------------------------------");

        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
        System.out.println("Sum: " + sum);

        //  Find the Product of All Elements in a List
        System.out.println("----------------------------- Find the Product of All Elements in a List-------------------------");
        int product = numbers.stream().reduce(1, (a, b) -> a * b);
        System.out.println("Product: "+ product);

        //Find the Average of All Elements in a List
        System.out.println("--------------Find the Average of All Elements in a List------------------------------------------");

        double average = numbers.stream().mapToInt(Integer::intValue).average().orElse(0);
        System.out.println(average);

        //Find the Maximum Element in a List
        System.out.println("-------------------------------Find the Maximum Element in a List--------------------------------");
        int maxEl = numbers.stream().max(Integer::compare).orElse(0);
        System.out.println("maxEl: "+ maxEl);

        //Find the Minimum Element in a List
        System.out.println("-------------------------------Find the Minimum Element in a List--------------------------------");
        int minimum = numbers.stream().min(Integer::compare).orElse(0);
        System.out.println("minimum: "+ minimum);

        //Count the Number of Elements in a List

        System.out.println("---------------------------------Count the Number of Elements in a List===================------");
        long count = numbers.stream().count();
        System.out.println("Count: "+ count);

        //Check if a List Contains a Specific Element
        System.out.println("--------------------------------Check if a List Contains a Specific Element----------------------");
        boolean contains = numbers.stream().anyMatch(n -> n ==3);
        System.out.println("contains 3 : "+ contains);

        //Filter Out Even Numbers from a List
        System.out.println("-------------------------------Filter Out Even Numbers from a List--------------------------------");
        List<Integer> even = numbers.stream().filter(n -> n % 2 == 0).collect(Collectors.toList());
        System.out.println("even: "+ even);

        // Filter Out Odd Numbers from a List
        System.out.println("-------------------------Filter Out Odd Numbers from a List----------------------------------------");
        List<Integer> odd = numbers.stream().filter(n -> n % 2 !=0).collect(Collectors.toList());
        System.out.println("Odd: "+ odd);

        //Convert a List of Strings to Uppercase
        System.out.println("----------------------------Convert a List of Strings to Uppercase-----------------------------------");
        List<String> uppercase = words.stream().map(String::toUpperCase).collect(Collectors.toList());
        System.out.println(uppercase);

        //  Convert a List of Integers to Their Squares

        System.out.println("------------------------ Convert a List of Integers to Their Squares ---------------------------------");
        List<Integer> square = numbers.stream().map(n -> n *n).toList();
        System.out.println("square: "+ square);

        // Find the First Element in  a List
        System.out.println("-------------------------------Find the First Element in  a List--------------------------------------");
        int firstEl = numbers.stream().findFirst().orElse(0);
        System.out.println(firstEl);

        //Find the Last Element in a List
        System.out.println("-----------------------------------Find the Last Element in a List-------------------------------------");
        int last = numbers.stream().reduce((a, b)-> b).orElse(0);
        System.out.println(last);


        // Check if All Elements in a List Satisfy a Condition
        System.out.println("------------------------Check if All Elements in a List Satisfy a Condition----------------------------");
        boolean allEven = numbers.stream().allMatch(n -> n % 2 == 0);
        System.out.println("All Even: "+ allEven);

        // Check if Any Element in a List Satisfies a Condition
        System.out.println("----------------------------- Check if Any Element in a List Satisfies a Condition-----------------------");
        boolean anyEven = numbers.stream().anyMatch(n -> n % 2 ==0);
        System.out.println("Any Even: "+ anyEven);

        // Remove Duplicate Elements from a List
        System.out.println("--------------------------------Remove Duplicate Elements from a List------------------------------------");
        List<Integer> uniqueNumbers = numbers.stream().distinct().collect(Collectors.toList());
        System.out.println("Unique Numbers: "+ uniqueNumbers);

        //Sort a List of Integer in Ascending Order
        System.out.println("---------------------------------Sort a List of Integer in Ascending Order-------------------------------");
        List<Integer> sortedNumbers = numbers.stream().sorted().collect(Collectors.toList());
        System.out.println("sortedNumber: "+sortedNumbers);

        // Sort a List of Integer in Desecending Order
        System.out.println("------------------------------------Sort a List of Integer in Desecending Order----------------------------");
        List<Integer> sortedNumber = numbers.stream().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        System.out.println("SortedNumber: "+sortedNumber);

        //Sort a List of String in Alphabetical Order

        System.out.println("--------------------------------------Sort a List of String in Alphabetical Order---------------------------");
        List<String> alpha = List.of("banana", "apple", "cherry");
        List<String> sortedWords = alpha.stream().sorted()
                .collect(Collectors.toList());
        System.out.println("Sorted Words: "+ sortedWords);

        // Sort a List of Strings by Their Length
        System.out.println("-------------------------------------------- Sort a List of Strings by Their Length-------------------------");
        List<String> sortedWords1 = alpha.stream().sorted(Comparator.comparingInt(String::length)).collect(Collectors.toList());
        System.out.println("Sorted Words by Length: " + sortedWords1);

        // Intermediate Level Question (21- 40)

        // Find the sum of Digits of a Number
        System.out.println("-----------------------------------Find the sum of Digits of a Number----------------------------------");

        int number = 12345;
        int sum1 = String.valueOf(number).chars().map(Character::getNumericValue).sum();
        System.out.println("Sum of Digits: "+ sum1);

        //Find the Factorial of a Number

        System.out.println("-----------------------------------Find the Factorial of a Number-----------------------------------");
        int faact = 5;
        int facorial = IntStream.rangeClosed(1, faact).reduce(1, (a, b)-> a * b);
        System.out.println("facorial: "+ facorial);

        // Find the Second - Largest Element in a List
        System.out.println("--------------------------------------------------Find the Second - Largest Element in a List--------------------------------------");
        int secondLargest = numbers.stream().sorted(Comparator.reverseOrder()).skip(1).findFirst().orElse(0);
        System.out.println("secondLargest: "+ secondLargest);

        //Find the Second-Smallest Element in a List

        System.out.println("-----------------------------------Find the Second-Smallest Element in a List----------------------------------------");
        int secondSmallest = numbers.stream().sorted().skip(1).findFirst().orElse(0);
        System.out.println("SecondSmallest: "+ secondSmallest);

        // Find the Longest String in a List

        System.out.println("---------------------------------------------Find the Longest String in a List---------------------------------");
        String longest = alpha.stream().max(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("longest: "+ longest);

        // Find the Shortest String in a List
        System.out.println("-------------------------------------Find the Shortest String in a List-----------------------------------");
        String shortest = alpha.stream().min(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("Shortest: "+ shortest);

        //Group a List of String by Their Length
        System.out.println("-----------------------------------------Group a List of String by Their Length--------------------------------------");

        Map<Integer, List<String>> groupedLength = alpha.stream().collect(Collectors.groupingBy(String::length));
        System.out.println("GroupedL Length: "+ groupedLength);

        // Group a List of Objects by a Specifc Attribute
        System.out.println("--------------------------------------------Group a List of Objects by a Specifc Attribute-----------------------------");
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

            public int getAge() {
                return age;
            }
        }

        List<Person> people = List.of(
                new Person("Alice", 25),
                new Person("Bob", 30),
                new Person("Charlie", 25)

        );

        Map<Integer, List<Person>> groupedByAge = people.stream().collect(Collectors.groupingBy(Person::getAge));
        System.out.println("Grouped By Age: "+ groupedByAge);

        // PArtition a List of Integer into Even and Odd Number
        System.out.println("------------------------------------ PArtition a List of Integer into Even and Odd Number-----------------------------------");
        Map<Boolean, List<Integer>> partioned = numbers.stream().collect(Collectors.partitioningBy(n -> n % 2 == 0));
        System.out.println("partioned: "+ partioned);

        // Merge Two Lists into a Single List

        System.out.println("------------------------------------- Merge Two Lists into a Single List-----------------------------");
        List<Integer> lis1 = List.of(1,2,3,4);
        List<Integer> list2 = List.of(3,4,5,6);
        List<Integer> merged = Stream.concat(lis1.stream(),list2.stream()).collect(Collectors.toList());
        System.out.println("Merged List: "+ merged);

        //Find the Intersection of Two lists
        System.out.println("------------------------------------Find the Intersection of Two lists-------------------------------");
        List<Integer> intersection = lis1.stream().filter(list2::contains).collect(Collectors.toList());
        System.out.println("Intersection List: "+ intersection);

        //Find the Union of Two Lists

        System.out.println("---------------------------------Find the Union of Two Lists------------------------------------");
        List<Integer> union= Stream.concat(lis1.stream(), list2.stream()).distinct().collect(Collectors.toList());
        System.out.println("union: "+ union);

        // Find the Difference Between two lists

        System.out.println("-----------------------------Find the Difference Between two lists---------------------------------");
        List<Integer> difference = lis1.stream().filter(n -> !list2.contains(n)).collect(Collectors.toList());
        System.out.println("Difference: "+ difference);

        // Count the Occurenece of Each Element in a List

        System.out.println("-----------------------------------------------------Count the Occurenece of Each Element in a List--------------------------------------------");
        List<String> fruits = List.of("apple", "banana", "apple", "orange");
        Map<String , Long> wordsCount = fruits.stream().collect(Collectors.groupingBy(s->s, Collectors.counting()));
        System.out.println("wordsCount: "+wordsCount);

        // Count the Occurrences of Each Character in a
        //String
        System.out.println("--------------------------------Count the Occurrences of Each Character in a String---------------------------");
        String inpput = "hello";
        Map<Character, Long> charCount = inpput.chars().mapToObj(c -> (char)c).collect(Collectors.groupingBy(c-> c, Collectors.counting()));
        System.out.println("CharsCount: "+ charCount);

        //Count the Occurrences of Each Word in a String
        System.out.println("------------------------------------------Count the Occurrences of Each Word in a String--------------------------------");
        String occurr ="hello world hello";
        Map<String, Long> wordCount = Arrays.stream(occurr.split(" ")).collect(Collectors.groupingBy(s -> s,Collectors.counting()));
        System.out.println("WordsCount: "+ wordCount);

//        . Count the Occurrences of Each Vowel in a String
        System.out.println("--------------------------------------------. Count the Occurrences of Each Vowel in a String-------------------------------------");
        Map<Character, Long> vowelChars = inpput.chars().mapToObj(c -> (char)c).filter(c -> "aeiou".contains(String.valueOf(c))).collect(Collectors.groupingBy(c -> c, Collectors.counting()));
        System.out.println("Vowels Count: "+ vowelChars);

        //Count the Occurrences of Each Digit in a String
        System.out.println("-------------------------------------------Count the Occurrences of Each Digit in a String------------------------------------------");
        String input23 = "hello 123 world 456";

        Map<Character, Long> digitCount = input23.chars().mapToObj(c-> (char)c).filter(Character::isDigit).collect(Collectors.groupingBy(c -> c, Collectors.counting()));
        System.out.println("DigitCount: "+ digitCount);

        // Reverse a List Using Streams
        System.out.println("-------------------------------------------Reverse a List Using Stream---------------------------------");
        List<Integer> reversed = numbers.stream().collect(Collectors.collectingAndThen(Collectors.toList(), list -> {
            Collections.reverse(list);
            return  list;
        }));

        System.out.println("Reversed List: "+ reversed);


//        Reverse a String Using Streams

        System.out.println("----------------------------------------------Reverse a String Using Streams--------------------------------------");
        String reversed1 = inpput.chars().mapToObj(c ->String.valueOf((char)c)).reduce("", (a, b)->b + a);
        System.out.println("reversed1: "+ reversed1);

// ADVANCED LEVEL QUESTION
        System.out.println("ADVANCED LEVEL QUESTION -----------------------ADVANCED LEVEL QUESTION");

        // Find the most Frequent Element in a List
        System.out.println("----------------------------------------------------------------Find the most Frequent Element in a List----------------------------");
        List<String> word2= List.of("apple", "banana", "apple", "orange","banana", "apple");
        String mostFrequent = word2.stream()
                .collect(Collectors.groupingBy(s->s, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        System.out.println("Most Frequent: "+ mostFrequent);

        // Find the Least Frequenct Element in a List

        System.out.println("------------------------------------------------- Find the Least Frequenct Element in a List----------------------------------------------");
        String leastFrequent = word2.stream()
                .collect(Collectors.groupingBy(s->s, Collectors.counting()))
                .entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        System.out.println("Least Frequent: "+leastFrequent);

        // find the First Non-repeated Character in a String
        System.out.println("---------------------------------------------------find the First Non-repeated Character in a String---------------------------------------");
        Character firstNonRepeated = inpput.chars().mapToObj(c -> (char)c)
                .collect(Collectors.groupingBy(c->c,LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue()==1)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        System.out.println("First Non-Repeated Character: "+ firstNonRepeated);

        // Find the First Repeated Character in a String
        System.out.println("-----------------------------------------------Find the First Repeated Character in a String-----------------------------------------------");
        Character firstRepeated = inpput.chars().mapToObj(c -> (char)c).collect(Collectors.groupingBy(c->c,LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        System.out.println("First Repeated : "+ firstRepeated);

        // Check  if a String is a Palindrome
        System.out.println("------------------------------------- Check  if a String is a Palindrome------------------------------------------");
        String plai = "madam";
        boolean CheckPlai = IntStream.range(0, plai.length()/ 2)
                .allMatch(i -> plai.charAt(i)== plai.charAt(plai.length() - 1 - i));
        System.out.println("Check Plaindrome: "+ CheckPlai);

        //Find All Anagrams of a String from a List

        System.out.println("-----------------------------------------------Find All Anagrams of a String from a List--------------------------------------");
        List<String> anagram = List.of("listen", "silent", "enlist", "google", "inlets");
        String  target= "silent";
       List<String> anagrams = anagram.stream()
                       .filter(word -> Arrays.equals(
                               word.chars().sorted().toArray(),
                               target.chars().sorted().toArray()
                       )).collect(Collectors.toList());
         System.out.println("Anangrams: "+ anagrams);

         //Generate the Fibonacci Sequence Using Streams
        System.out.println("----------------------------------------------Generate the Fibonacci Sequence Using Streams--------------------------------------------------------");

        Stream.iterate(new int[]{0,1}, fib -> new int[]{fib[1], fib[0] +fib[1]}).limit(10).map(fib -> fib[0]).forEach(System.out::println);

        // Generate a List of Random Number using Streams

        System.out.println("---------------------------------------------Generate a List of Random Number using Streams--------------------------------------");
        List<Integer> randomNumbers = Stream.generate(() -> new Random().nextInt(100)).limit(10).collect(Collectors.toList());
        System.out.println("Random Numbers: "+ randomNumbers);

        //Flatten a List of Lists into a Single List

        System.out.println("----------------------------------------------------Flatten a List of Lists into a Single List----------------------------------");
        List<List<Integer>> listOfList = List.of(
                List.of(1,2,3),
                List.of(4,5,6),
                List.of(7,8,9)
        );

        List<Integer> flattened = listOfList.stream()
                .flatMap(List::stream).collect(Collectors.toList());
        System.out.println("Flattened List: "+ flattened);

        // Find the Sum of All Even Numbers in a Nested List
        System.out.println("---------------------------------------------------Find the Sum of All Even Numbers in a Nested List------------------------------------");
        int sumEven = listOfList.stream().flatMap(List::stream).filter(n -> n % 2 == 0).mapToInt(Integer::intValue).sum();
        System.out.println("SumEven: "+ sumEven);

        // Sum of All Odd Numbers in a Nested List
        System.out.println("-------------------------------------------------Sum of All Odd Numbers in a Nested List------------------------------------------------");
        int sumOdd = listOfList.stream().flatMap(List::stream).filter(n -> n % 2 !=0).mapToInt(Integer::intValue).sum();
        System.out.println("Odd Number: "+ sumOdd);

        //Find the Longest Palindrome in a List of String

        System.out.println("------------------------------------------------Find the Longest Palindrome in a List of String-----------------------------------------");
        List<String> ListPla = List.of("madam", "racecar", "apple", "banana", "level");
        String longestPlai = ListPla.stream()
                .filter(word -> word.equals(new StringBuilder(word).reverse().toString()))
                .max(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("LongestPlai: "+ longestPlai);


        // Find the Shortest Palindrom in a List of String
        System.out.println("------------------------------------------------------- Find the Shortest Palindrom in a List of String---------------------------------------------");
        String ShortestPlaind = ListPla.stream()
                .filter(word -> word.equals(new StringBuilder(word).reverse().toString()))
                .min(Comparator.comparingInt(String::length))
                .orElse("");
        System.out.println("Shortest Palindrome: " + ShortestPlaind);


        // Find the Longest Word in a String
        System.out.println("--------------------------------------------------Find the Longest Word in a String---------------------------------------------");
        String longestword = "Hello world this is Rajkumar";
        String lw = Arrays.stream(longestword.split(" ")).max(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("LongestWords: "+lw);

        // FIND THE SHORTEST WORD IN A STRING

        System.out.println("--------------------------------------------FIND THE SHORTEST WORD IN A STRING------------------------------------------------------------");
        String shortedWord = Arrays.stream(longestword.split(" ")).min(Comparator.comparingInt(String::length)).orElse("");
        System.out.println("ShortestWord: "+ shortedWord);

        // Find the Number of Words in a String
        System.out.println("---------------------------------Find the Number of Words in a String-------------------------------");
        long worldCount = Arrays.stream(longestword.split(" ")).count();
        System.out.println("worldCount: "+ worldCount);

        //Group Employees by Department and Calculate Average Salary

        System.out.println("--------------------------------Group Employees by Department and Calculate Average Salary-------------------------------------------");
        class Employee{
            String name;
            String department;
            int salary;

            Employee(String name, String department, int salary){
                this.name= name;
                this.department = department;
                this.salary = salary;
            }

            public String getName() {
                return name;
            }

            public int getSalary() {
                return salary;
            }

            public String getDepartment() {
                return department;
            }

            @Override
            public String toString() {
                return name+ " " + department + " "+ salary;
            }
        }
        List<Employee> employees = List.of(
                new Employee("Alice", "HR", 50000),
                new Employee("Bob", "IT", 60000),
                new Employee("Charlie", "HR", 55000)
        );
        Map<String, Double> avgSalary = employees.stream()
                .collect(Collectors.groupingBy(Employee::getDepartment, Collectors.averagingDouble(Employee::getSalary)));
        System.out.println("Average Salary by  Department: "+ avgSalary);


        // . Find the Top N Highest-Paid Employees
        System.out.println("---------------------------------------------. Find the Top N Highest-Paid Employees---------------------------------------------");

        List<Employee> topN = employees.stream()
                .sorted(Comparator.comparingDouble(Employee::getSalary).reversed()).limit(2).collect(Collectors.toList());
        System.out.println("Top 2 Employees: "+ topN);

        // Remove All Vowels From a String

        System.out.println("----------------------------------------------Remove All Vowels From a String------------------------------------");
        String RemoVow = "hello world";
        String result = RemoVow.chars().filter(c -> !"aeiou".contains(String.valueOf((char)c)))
                .mapToObj(c -> String.valueOf((char) c)).collect(Collectors.joining());
        System.out.println("Result: "+ result);

        // Remove All Consonants From a String

        System.out.println("-----------------------------------------------Remove All Consonants From a String----------------------------------------");
        String result12 = RemoVow.chars()
                .filter(c -> "aeiou".contains(String.valueOf((char)c)))
                .mapToObj(c -> String.valueOf((char) c)).collect(Collectors.joining());
        System.out.println("Result: "+ result12);

        // Remove All Digits from a String
        System.out.println("------------------------------------------Remove All Digits from a String---------------------------------------");
        String input = "hello 123 world";
        String result13 = input.chars().
                filter(c -> !Character.isDigit(c))
                .mapToObj(c -> String.valueOf((char) c))
                .collect(Collectors.joining());
        System.out.println("Remove All Digits: "+ result13);

        // Remove All Special Characters from a String

        System.out.println("---------------------------------- Remove All Special Characters from a String------------------------------------------");
        String SpecialChar = "hello@world!";
        String specChar = SpecialChar.chars()
                .filter(c -> Character.isLetterOrDigit(c) || Character.isWhitespace(c))
                .mapToObj(c -> String.valueOf((char) c))
                .collect(Collectors.joining());
        System.out.println("RemoveAllspecial : "+ specChar);

//        Extract All Digits from a String and Sum Them

        System.out.println("------------------------------------------------Extract All Digits from a String and Sum Them-------------------------------------");

        String input14 = "hello 123 world 456";
        int sumD = input14.chars()
                .filter(Character::isDigit)
                .map(Character::getNumericValue)
                .sum();
        System.out.println("Sum of Digits: "+ sumD);

        // Extract All Words from a String and Count Their Occurrences

        System.out.println("------------------------------------Extract All Words from a String and Count Their Occurrences-----------------------------------------");
        String AllWordOcurre = "hello world hello";
        Map<String ,Long> wordCounts = Arrays.stream(AllWordOcurre.split(" "))
                .collect(Collectors.groupingBy(s -> s,Collectors.counting()));
        System.out.println("Words Count: " + wordCounts);

//        Extract All Unique Words from a String
        System.out.println("------------------------------------------ Extract All Unique Words from a String---------------------------------------------------");
        List<String> uniqueWords = Arrays.stream(AllWordOcurre.split(" ")).distinct().collect(Collectors.toList());
        System.out.println("Unique Words: "+ uniqueWords);


//        Extract All Palindromic Words from a String
        System.out.println("-------------------------------------------Extract All Palindromic Words from a String-----------------------------------------------");
        String Pladni = "madam racecar apple banana level";
        List<String> palindromes =  Arrays.stream(Pladni.split(" "))
                .filter(word -> word.equals(new StringBuilder(word).reverse().toString())).toList();
        System.out.println("Plaindromes: "+ palindromes);

//        Extract All Words Starting with a Specific Letter
        System.out.println("----------------------------------------------- Extract All Words Starting with a Specific Letter----------------------------------------------------");

        String startwith = "hello world this is a test";
        List<String> wordsStartingWithT = Arrays.stream(startwith.split(" "))
                .filter(w -> w.startsWith("t")).toList();
        System.out.println("wordsStartingWithT : "+ wordsStartingWithT);

        // Extract All Words Ending with a Specific Letter
        System.out.println("--------------------------------------------------Extract All Words Ending with a Specific Letter------------------------------------------------");

        List<String> endWithB = Arrays.stream(startwith.split(" "))
                .filter(w -> w.endsWith("d")).toList();
        System.out.println("endWithB : "+ endWithB);

        // Find the Sum of Squares of All Elements in a List
        System.out.println("---------------------------------------------------  Find the Sum of Squares of All Elements in a List---------------------------------------------------");

        int sumOfCubes = numbers.stream()
                .mapToInt(n -> n * n * n).sum();
        System.out.println("Sum of Cubes: "+ sumOfCubes);

//        Find the Sum of All Prime Numbers in a List

        System.out.println("------------------------------------------ Find the Sum of All Prime Numbers in a List-------------------------------------------");


        int sumOfPrimes = numbers.stream()
                .filter(Main::isPrime)
                .mapToInt(Integer::intValue).sum();
        System.out.println("Sum of Prime Number: "+ sumOfPrimes);


        //. Find the Sum of All Elements Greater Than a
        //Specific Value

        System.out.println("--------------------------------------Find the Sum of All Elements Greater Than a Specific Value-----------------------------------------------------------");

        int threshold = 3;
        int sum34 = numbers.stream().filter(n -> n > threshold).mapToInt(Integer::intValue).sum();
        System.out.println("Sum of Elements >" + threshold + ": "+ sum34);



    }
    public static boolean isPrime(int n){
        if(n <= 1) return  false;
        for(int i =2;i * i <= n;i++){
            if(n % 2 ==0) return  false;
        }
        return  true;
    }

}

