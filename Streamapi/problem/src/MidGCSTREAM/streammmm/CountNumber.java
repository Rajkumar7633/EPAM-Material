package MidGCSTREAM.streammmm;

import java.util.List;

public class CountNumber {

    public static void main(String[] args) {
        List<Integer> numbers = List.of(1,2,3,4,5);

        long countN = numbers.stream().count();
        System.out.println("Count Total: "+ countN);
    }
}
