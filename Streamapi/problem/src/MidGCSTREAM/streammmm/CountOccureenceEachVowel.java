package MidGCSTREAM.streammmm;

import java.util.Map;
import java.util.stream.Collectors;

public class CountOccureenceEachVowel {

    public static void main(String[] args) {
        String input = "hello world";
        Map<Character, Long> vowelCount = input.chars().mapToObj(c -> (char) c)
                .filter(c -> "aeiou".contains(String.valueOf(c)))
                .collect(Collectors.groupingBy(c -> c, Collectors.counting()));

        System.out.println("Vowel Class: "+ vowelCount);
    }

}
