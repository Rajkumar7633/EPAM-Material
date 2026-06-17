package MidGCSTREAM.streammmm;

import java.util.List;
import java.util.stream.Collectors;

public class SortListAscending {

    public static void main(String[] args) {
        List<Integer> numbers =List.of(3,1,2,3,4,5);
        List<Integer> sortedNum = numbers.stream().sorted().collect(Collectors.toList());
        System.out.println("Sorted Number: "+ sortedNum);
    }
}
