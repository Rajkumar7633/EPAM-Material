package MidGCSTREAM.streammmm;

import java.util.List;

public class SecondSmallest {

    public static void main(String[] args) {
        List<Integer> numbers = List.of(1,2,3,4,5);
        int secondSmall = numbers.stream()
                .sorted()
                .skip(1)
                .findFirst()
                .orElse(0);

        System.out.println("Second Smallest: " + secondSmall);
    }
}
