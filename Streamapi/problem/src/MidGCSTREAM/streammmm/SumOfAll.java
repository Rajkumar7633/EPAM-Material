package MidGCSTREAM.streammmm;

import java.util.List;

public class SumOfAll {

    public static void main(String[] args) {
        List<Integer> numbers = List.of(1,2,3,4,5);
//        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
//        int sum = numbers.stream().reduce(0, (a, b)-> a + b);
        int sum = numbers.stream().reduce(0 ,Integer::sum);
        System.out.println("Sum: "+ sum);
    }
}
