//Q14) Given a list of strings, convert them into a Map where key is string and value is its length.
import java.util.*;
import java.util.stream.Collectors;

public class problem14 {
    public static void main(String[] args) {
        List<String> list= Arrays.asList("apple", "orange", "raj");

        Map<String, Integer> CV = list.stream().collect(Collectors.toMap(
                str -> str,
                str -> str.length()
        ));
        System.out.println(CV);
    }
}
