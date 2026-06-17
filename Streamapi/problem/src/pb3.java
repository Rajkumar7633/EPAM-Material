//Given a list of integers, find the maximum value using streams.

import java.util.*;
public class pb3 {

    public static void main(String[] args) {
        List<Integer> numbers = Arrays.asList(45, 12, 89, 33, 67);

        int maxnum = numbers.stream().max(Integer::compareTo).get();
        System.out.println(maxnum);
    }
}
