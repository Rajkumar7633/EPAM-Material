

import java.util.*;

public class PaginationSkip {
    public static void main(String[]args){
        List<String> list = List.of("U1", "U2", "U3", "U4", "U5", "U6");
        int page = 1;
        int size = 2;

        list.stream().skip((page-1)*size).limit(size).forEach(System.out::println);
    }

}
