package MidGCSTREAM.streammmm;

import java.util.Map;
import java.util.stream.Collectors;

public class CountOccurenceEachdigit {

    public static void main(String[] args) {
        String input = "hello 123 world 456";
        Map<Character, Long> digitCounts = input.chars().mapToObj(c -> (char) c).filter(Character::isDigit).collect(Collectors.groupingBy(c -> c, Collectors.counting()));
        System.out.println("Digit Count: "+ digitCounts);
    }
}
