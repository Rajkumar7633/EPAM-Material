import java.util.*;
import java.util.stream.Collectors;

//Given a list of names, convert all names to uppercase.
public class pb2 {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("alice", "bob", "charlie");

        List<String> upper = names.stream().map(String::toUpperCase).collect(Collectors.toList());
        System.out.println(upper);
    }
}


/// Expected output: ["ALICE", "BOB", "CHARLIE"]
