package MidGCSTREAM.streammmm;

import java.util.List;

public class AverageAll {

    public static void main(String[] args) {
        List<Integer> number = List.of(1,2,3,4,5);
        double average = number.stream().mapToInt(Integer::intValue).average().orElse(0);
        System.out.println("AverageAll :" + average);
    }
}
