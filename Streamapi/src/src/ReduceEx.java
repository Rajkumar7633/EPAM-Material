import java.util.*;
public class ReduceEx {

    public static void  main(String[] args){
        List<String> words = List.of("My","Name","is", "Raj");

        Optional<String> result = words.stream().reduce((a, b) -> a+ " " + b);

        result.ifPresent(System.out::println);
    }
}
