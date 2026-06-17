//Q5) Given a list of integers, return a list containing square of each number.

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class problem5 {
    public static void main(String[] args) {
        List<Integer> list = Arrays.asList(2,4,8,9);
        List<Integer> square =  list.stream().map(x -> x * x).collect(Collectors.toList());
        System.out.println(square);
    }
}
