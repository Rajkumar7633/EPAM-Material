
//Q4) Given a list of strings, find the string with minimum length.
import java.util.*;
public class problem4 {

    public  static void main(String[]args){
        List<String> list = Arrays.asList("raj", "kumar", "rabi");
        String minle = list.stream().min(Comparator.comparing(String::length)).orElse("");
        System.out.println(minle);

    }
}
