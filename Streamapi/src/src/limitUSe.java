import java.util.List;

public class limitUSe {
    public static void main(String[] args) {
        List<String> data = List.of("U1", "U2", "U3", "U4","U5");
        // skip the first one and print maximu 3 like U2, U3, U4
        data.stream().skip(1).limit(3).forEach(System.out::println);
    }
}
