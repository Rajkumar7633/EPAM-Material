//Given a list of integers, calculate the sum of all even numbers.

import java.util.*;
public class pb4 {

    public static void main(String[] args) {

        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8);

        int sumall = numbers.stream().filter(s -> s % 2 ==0).mapToInt(Integer::intValue).sum();
        System.out.println(sumall);
    }

}
