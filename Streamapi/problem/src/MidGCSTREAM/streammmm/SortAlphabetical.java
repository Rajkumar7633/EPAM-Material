package MidGCSTREAM.streammmm;

import java.util.List;
import java.util.stream.Collectors;

public class SortAlphabetical {

    public static void main(String[] args) {

        List<String> words = List.of("banana", "apple", "cherry");
        List<String> sortedWords = words.stream().sorted().collect(Collectors.toList());
        System.out.println("Sorted Words: "+ sortedWords);
    }
}
