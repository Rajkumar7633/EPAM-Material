package MidGCSTREAM;

import java.util.List;

// Sum of all element in a list

public class Problem1 {

    public static void main(String[] args) {
        List<Integer> numbers = List.of(1, 2,3,4,5);
        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
        System.out.println("Sum: "+ sum);
    }
}
