package MidGCSTREAM.streammmm;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GroupListByTheirLength {

    public static void main(String[] args) {
        List<String> words = List.of("apple", "cherry","banana", "kiwi");

        Map<Integer, List<String>> groupedByLength = words.stream()
                .collect(Collectors.groupingBy(String::length));
        System.out.println("Grouped By Length: "+ groupedByLength);
    }
}
