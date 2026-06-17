package MidGCSTREAM.streammmm;

import java.util.Map;
import java.util.stream.Collectors;

public class CountTheOccurenceEachCharacter {

    public static void main(String[] args) {
        String input = "Helloworld";
        Map<Character, Long> charCount = input.chars().mapToObj(c -> (char)c).collect(Collectors.groupingBy(c -> c, Collectors.counting()));
        System.out.println("Character Counts: "+ charCount);
    }
}
