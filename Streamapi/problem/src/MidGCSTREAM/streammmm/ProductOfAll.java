package MidGCSTREAM.streammmm;

import java.util.List;

public class ProductOfAll {

    public static void main(String[] args) {
        List<Integer> numbers = List.of(1,2,3,4,5);

        int prod = numbers.stream().reduce(1,(a, b)-> a*b);
        System.out.println("Product: "+ prod);
    }
}
