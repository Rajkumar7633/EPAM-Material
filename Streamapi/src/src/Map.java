import java.util.*;
public class Map {

    public static void main(String[] args) {
//        List<String> data= List.of("raj", "vikash");
        List<Integer> data = List.of(100, 200,300);
//        data.stream().map(String::toUpperCase).forEach(System.out::println);
        data.stream().mapToDouble
                (t -> t * 1.18)
                .forEach(System.out::println);
    }

}
