package MidGCSTREAM.streammmm;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class RemoveDupli {


    public static void main(String[] args) {


        List<Integer> numbers = List.of(1, 2, 3, 4, 5,2);

        List<Integer> uniqueNum = numbers.stream()
                .distinct().collect(Collectors.toList());
        System.out.println("Unique Numbers: "+ uniqueNum);
    }
}
