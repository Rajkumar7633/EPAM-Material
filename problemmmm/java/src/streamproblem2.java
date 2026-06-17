//Problem 2: Top K Frequent Elements
//Task:
//Given a list of integers and an integer k, return a list of the k most frequent elements in descending
// order of frequency. If multiple elements have the same frequency, order them by their value.
//input :1 1 1 2 2 3 3 3 4 5 5 5 5
//3
//output : Top 3 frequent elements: [5, 1, 3]
// (5 appears 4 times, 1 and 3 appear 3 times each; 1 comes before 3 because of value ordering)

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.*;
public class streamproblem2{
    public static  void main(String[] args){
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter Integer seperated by space");

        String input = sc.nextLine();
        List<Integer> numbers = Arrays.stream(input.split("\\s+")).filter(s -> !s.isEmpty()).map(Integer::parseInt).collect(Collectors.toList());
        //Input: K
        System.out.println("Enter K");
        int k = sc.nextInt();
        // count
        Map<Integer, Long>  map = numbers.stream().collect(Collectors.groupingBy(n -> n,Collectors.counting()));

        // sort  by frequency
        List<Integer> result = map.entrySet().stream().sorted(Comparator.comparing(Map.Entry<Integer,Long>::getValue,Comparator.reverseOrder()).thenComparing(Map.Entry::getKey)).limit(k).map(Map.Entry::getKey).collect(Collectors.toList());


        System.out.println("Top "+ k +" Frequent elements: "+ result);

    }
}
