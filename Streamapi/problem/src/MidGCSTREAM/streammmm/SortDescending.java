package MidGCSTREAM.streammmm;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class SortDescending {

    public static void main(String[] args) {

        List<Integer> numbers = List.of(1,2,3,4,5);
        List<Integer> sortedNum = numbers.stream().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        System.out.println(sortedNum);
    }
}
