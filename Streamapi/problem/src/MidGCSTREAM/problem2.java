package MidGCSTREAM;

// find the product of all element in a list

import java.util.List;

public class problem2 {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(1,2,3,4,5);
        int product = numbers.stream().reduce(1, (a, b) -> a * b);
        System.out.println("Product : "+ product);
    }

}
