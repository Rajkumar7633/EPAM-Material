//Given a list of words, group them by their first letter.
import java.util.*;
import java.util.stream.Collectors;

public class pb5 {

    public static void main(String[] args) {
        List<String> words = Arrays.asList("apple", "banana", "apricot", "blueberry", "cherry");

        Map<Character,List<String>> wd = words.stream().collect(Collectors.groupingBy(s -> s.charAt(0)));
        System.out.println(wd);
    }
}
