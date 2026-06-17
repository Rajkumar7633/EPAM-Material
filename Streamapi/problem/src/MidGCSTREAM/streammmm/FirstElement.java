package MidGCSTREAM.streammmm;

import java.util.List;

public class FirstElement {
    public static void main(String[] args) {


        List<Integer> numbers = List.of(1, 2, 3, 4, 5);
        int first = numbers.stream().findFirst().orElse(0);
        System.out.println(first);
    }

}
