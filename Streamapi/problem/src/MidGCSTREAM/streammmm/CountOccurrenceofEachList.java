package MidGCSTREAM.streammmm;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CountOccurrenceofEachList {

    public static void main(String[] args) {
        List<String> words = List.of("apple", "banana","banana", "apple", "orange");

        Map<String, Long> wordCount = words.stream()
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()));
        System.out.println("Word Count: "+ wordCount);
    }
}
