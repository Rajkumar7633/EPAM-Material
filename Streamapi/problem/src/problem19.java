
// Q19) Given a list of integers, return a list of distinct numbers multiplied by 10.
import java.util.*;
import java.util.stream.Collectors;

public class problem19 {

    public static void main(String[] args) {
        List<Integer> list = Arrays.asList(2,10,20,4,5);

      List<Integer> res = list.stream().distinct().map(n -> n * 10).collect(Collectors.toList());

        System.out.println(res);

    }

}
