package MidGCSTREAM.Advanced;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class pb1 {

    public static void main(String[] args) {
        // find the most Frequent Elemnent in a List
        List<String> words = List.of("apple", "banana", "apple", "orange", "banana","apple");
        String mostFrequents = words.stream()
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse(null);
        System.out.println("Most Frequent: "+ mostFrequents);

        // Find the least Frequence Element in a List

        String leastFrequent = words.stream()
                .collect(Collectors.groupingBy(s-> s, Collectors.counting()))
                .entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        System.out.println("Least Frequent: "+ leastFrequent);

        // Find the First Non-Repeated Character

        String input = "hello";

        Character firstNonRepeated = input.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(c -> c, LinkedHashMap::new,Collectors.counting()))
                .entrySet().stream().filter(entry -> entry.getValue()==1).map(Map.Entry::getKey).findFirst().orElse(null);
        System.out.println("first Non-Repeated Character: "+ firstNonRepeated);


        // Find the First Repeated Character in a String

        Character firstRepeated = input.chars()
                .mapToObj(c ->(char) c)
                .collect(Collectors.groupingBy(c -> c, LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        System.out.println("First Repeated Character: "+ firstRepeated);



    }
}
