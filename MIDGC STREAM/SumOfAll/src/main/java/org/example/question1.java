package org.example;


// Sum of all Elements in a list

import java.util.List;

public class question1 {

    public static void main(String[]args) {
        List<Integer> numbers = List.of(1,2,3,4,5);
        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
        System.out.println("Sum: "+ sum);
    }
}
