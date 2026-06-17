// Given a list of strings, find the longest string using reduce().
import java.util.*;
public class problem20 {

    public static void main(String[] args) {

        List<String> list =  Arrays.asList("raj", "Krishna", "Naveen");

        String hel = list.stream().reduce("", (s1, s2) -> s1.length() >= s2.length() ? s1 : s2);
        System.out.println(hel);
    }
}
