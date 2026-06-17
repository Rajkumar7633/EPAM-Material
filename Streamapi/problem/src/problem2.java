
//Q2) Given a list of integers, find the sum of all odd numbers.
import  java.util.*;
public class problem2 {

    public static void main(String[] args) {
        List<Integer> list = Arrays.asList(1,2,3,4,5,6,7,8);
        int oddnum = list.stream().filter(num -> num % 2 != 0).mapToInt(Integer::intValue).sum();
        System.out.println(oddnum);
    }
}
