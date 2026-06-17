//Q17) Given a list of integers, sort them in descending order without using Comparator.reverseOrder().
import java.util.*;
import java.util.stream.Collectors;

public class problem17 {

    public static void main(String[] args) {
        List<Integer> list = Arrays.asList(5 , 7,8,9,4,5);
       List<Integer> ls =  list.stream().sorted((a, b) -> Integer.compare(b, a)).collect(Collectors.toList());
       System.out.println(ls);
    }
}
