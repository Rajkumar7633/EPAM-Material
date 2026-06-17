import java.util.Arrays;
import java.util.List;

// Q1) Given a list of integers, find the maximum element using reduce().
public class problem1 {

    public static void main(String[]args){

        List<Integer> list = Arrays.asList(10,25,7,40,50);
        int max = list.stream().reduce(Integer.MIN_VALUE,Integer::max);
        System.out.println(max);
    }
}
