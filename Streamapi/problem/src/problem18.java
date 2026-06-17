//Q18) Given a list of strings, group them by length and count how many strings per length.
import java.util.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class problem18 {

    public static void main(String[] args) {
        List<String> ls = Arrays.asList("raj" , "Krishna", "vansh");

        Map<Integer, Long> op = ls.stream().collect(Collectors.groupingBy(String::length, Collectors.counting()));
        System.out.println(op);
    }
}
