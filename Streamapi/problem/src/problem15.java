//Q15) Given a list of integers, find the difference between max and min values.
import java.util.*;
public class problem15 {

    public static void main(String[] args) {
        List<Integer> list = Arrays.asList(2, 5,6,7,8,9,10);
        int max = list.stream().reduce(Integer.MIN_VALUE, Integer::max);
        int min =list.stream().reduce(Integer.MAX_VALUE, Integer::min);
        int diff = max - min;
        System.out.println(diff);

    }
}
