//Q12) Given a list of strings, filter out blank or empty strings.
import java.util.*;
import java.util.stream.Collectors;

public class problem12 {

    public static void main(String[] args) {
        List<String>  list = Arrays.asList("apple", "", "raj","");
        List<String> ep= list.stream().filter(s -> !s.isEmpty()).collect(Collectors.toList());
        System.out.println(ep);
    }
}
