package MidGCSTREAM.streammmm;

import java.util.List;
import java.util.stream.Collectors;

public class DifferenceBtnTwoli {

    public static void main(String[] args) {
        List<Integer> list1 = List.of(1,2,3,4);
        List<Integer> list2 = List.of(3,4,5,6);

        List<Integer> difference = list1.stream().filter(n -> !list2.contains(n)).collect(Collectors.toList());
        System.out.println("Difference: "+ difference);
    }
}
