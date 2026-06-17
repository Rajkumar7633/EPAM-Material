//Q9) Given a list of strings, group them by their first character.
import  java.util.*;
import java.util.stream.Collectors;

public class problem9 {

    public static void main(String[] args) {
        List<String> list = Arrays.asList("raj", "vansh", "kamal", "ramesh");

        Map<Character, List<String>> map = list.stream().collect(Collectors.groupingBy(s -> s.charAt(0)));
        System.out.println(map);

    }
}

//{R : [Raj, Ramesh], V ; [Vanshj]}c