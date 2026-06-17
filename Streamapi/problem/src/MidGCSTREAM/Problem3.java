package MidGCSTREAM;

// Find the maximum element in a list

import java.util.List;

public class Problem3 {

    public static void main(String[] args) {
        List<Integer> numbers = List.of(1,2,3,45);

        int max = numbers.stream().max(Integer::compare).orElse(0);
        System.out.println("Max: "+ max);
    }
}
