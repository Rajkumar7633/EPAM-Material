import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

// Q7) Given a list of strings, sort them alphabetically ignoring case.
public class problem7 {

    public static void main(String[] args) {
        List<String> list = Arrays.asList("raj", "kamal","krishna");
        List<String> alpa = list.stream().sorted(String.CASE_INSENSITIVE_ORDER).collect(Collectors.toList());

        System.out.println(alpa);
    }
}
