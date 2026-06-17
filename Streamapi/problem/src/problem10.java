///Q10) Given a list of strings, find the total number of characters across all strings.

import java.util.*;
public class problem10 {
    public static void main(String[] args) {


        List<String> list = Arrays.asList("raj", "kamal");
        int total = list.stream().mapToInt(String::length).sum();
        System.out.println(total);
    }
}

