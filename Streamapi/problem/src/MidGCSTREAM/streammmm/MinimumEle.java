package MidGCSTREAM.streammmm;

import java.util.List;

public class MinimumEle {

    public static void main(String[] args) {
        List<Integer>  number = List.of(1,2,3,4,5);
        int num = number.stream().min(Integer::compare).orElse(
                0
        );
        System.out.println("Min : "+ num);
    }
}
