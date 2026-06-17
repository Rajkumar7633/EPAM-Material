// Given a list of strings, return a list containing only the strings that start with the letter "A", converted to uppercase, and sorted alphabetically.

import java.util.Arrays;
import java.util.Scanner;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.*;
public class problem01 {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Entre string spreated by space: ");

        // String  input = sc.nextLine();
        // List<String> list= Arrays.asList(input.split("\\s+"));
        // List<String> result = list.stream().filter(s -> s.startsWith("A")|| s.startsWith("a")).map(String::toUpperCase).sorted().collect(Collectors.toList());

        // result.forEach(System.out::println);

        Arrays.stream(sc.nextLine().split("\\s+")).filter(s -> s.toLowerCase().startsWith("a")).map(String::toUpperCase).sorted().forEach(System.out::println);


    }
    
}
