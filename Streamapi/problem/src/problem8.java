//Q8) Given a list of integers, find the third smallest element.
import  java.util.*;
public class problem8 {
    public static void main(String[] args) {
        List<Integer> list = Arrays.asList(50, 12,1, 45, 22);

        int thirdLargest = list.stream().distinct().sorted().skip(2).findFirst().get();
        System.out.println(thirdLargest);

    }
}
