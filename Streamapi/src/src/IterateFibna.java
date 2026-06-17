//Fibonacci Series

import java.util.stream.Stream;

public class IterateFibna {

    public static void main(String[] args) {
        Stream.iterate(new int[]{0,1},
                arr -> new int []{arr[1], arr[0] + arr[1]}).limit(10).map(arr -> arr[0]).forEach(System.out::println);
    }
}
