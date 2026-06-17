package MidGCSTREAM.streammmm;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class OccurrenceEachWordString {

    public static void main(String[] args) {
        String input = "hello world hello";

        Map<String, Long> wordCounts = Arrays.stream(input.split(" ")).collect(Collectors.groupingBy(s -> s, Collectors.counting()));
        System.out.println("Word Count: "+ wordCounts);
    }
}
