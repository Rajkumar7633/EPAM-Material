import java.util.List;

public class forEachOrderedforEach {

    public static void main(String[] args) {
        List<Integer> data = List.of(1,2,5,3);

        System.out.println("This is normal ForEach");
        // this is very fast but unordered
        data.parallelStream().forEach(System.out::println);

        System.out.println("This is forEachOrdered");
        //this is slow but ordered
        data.parallelStream().forEachOrdered(System.out::println);
    }
}
