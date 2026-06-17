import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

//Q3) Given a list of strings, count how many strings have length greater than 5.
public class problem3 {

    public static void main(String[] args) {

        List<String> list = Arrays.asList("Rajaka", "vanshod", "raj", "umes");

        long gree = list.stream().filter(str -> str.length() > 5).count();
        System.out.println(gree);

    }
}
