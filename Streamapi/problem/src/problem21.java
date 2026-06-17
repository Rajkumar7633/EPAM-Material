
//Q21) Given a list of integers, partition the list into multiples of 3 and non-multiples of 3.
import java.util.*;
import java.util.stream.Collectors;

public class problem21 {

    public static void main(String[] args) {
        List<Integer> res = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        Map<Boolean, List<Integer>> map = res.stream().collect(Collectors.partitioningBy(n -> n % 3 ==0));

        List<Integer> mof3 = map.get(true);
        List<Integer> nmof3 = map.get(false);

        System.out.println("Multiple of 3 :" + mof3);
        System.out.println("NonMultiple of 3: "+ nmof3);
    }
}
