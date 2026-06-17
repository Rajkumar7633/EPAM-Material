//
//Given a list of integers, count how many numbers are greater than 10.
import java.util.*;
public class pb1 {

    public static void main(String[] args) {
        List<Integer> numbers = Arrays.asList(5, 12, 8, 21, 3, 15, 7);;

        long num = numbers.stream().filter(i -> i > 10).count();
        System.out.println(num);
    }
}
