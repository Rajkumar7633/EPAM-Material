package MidGCSTREAM.streammmm;

import java.util.List;
import java.util.stream.Collectors;

public class StrinUpperCase {

    public static void main(String[] args) {
        List<String> words =  List.of("hello", "worlds");
        List<String> upperCaseWord = words.stream().map(String::toUpperCase).collect(Collectors.toList());

        System.out.println("UpperCase Words: "+ upperCaseWord);
    }
}
