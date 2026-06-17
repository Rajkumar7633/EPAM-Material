package MidGCSTREAM.streammmm;

import java.util.List;
import java.util.stream.Collectors;

public class FilterEvenNu {

    public static void main(String[] args) {

        List<Integer> numbers = List.of(1, 2, 3, 4, 5);
        List<Integer> evenNumber = numbers.stream().filter(n -> n % 2 == 0).collect(Collectors.toList());
        System.out.println("Even Number: "+ evenNumber);
    }

}
