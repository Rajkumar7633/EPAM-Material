package org.example.Lambdas;

import java.util.Arrays;
import java.util.List;

public class ChainingWithCollections {

    static void main(String[]args) {
        List<Integer> numbers = Arrays.asList(5,2,8,1,9,3);

        numbers.stream()
                .filter(n -> n >3) // keep number > 3
                .sorted((a, b)-> a - b) // sort descending
                .forEach(n -> System.out.print(n + " "));
    }
}
