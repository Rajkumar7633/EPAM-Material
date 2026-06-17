

//Q6) Given a list of integers, remove duplicates and preserve insertion order.
import java.util.*;
import java.util.stream.Collectors;

public class problem6 {

    public static void main(String[] args) {
        List<Integer> list  = Arrays.asList(1, 2,3,1,2,6,7);

        List<Integer> dupl = list.stream().distinct().collect(Collectors.toList());
        System.out.println(dupl);
    }
}
