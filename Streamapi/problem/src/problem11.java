//Q11) Given a list of integers, find the product of all elements.
import  java.util.*;
public class problem11 {

    public static void main(String[] args) {
        List<Integer> list = Arrays.asList(1,2,3, 5);

        int prod = list.stream().reduce(1, (a ,b) -> a* b);
        System.out.println(prod);
    }
}
