package MidGCSTREAM;


import java.util.List;

// find the average of all element in a list
public class Problem4 {

    public static void main(String[] args) {
        List<Integer> numbers = List.of(1,2,3,4);

        double average = numbers.stream().mapToInt(Integer::intValue).average().orElse(0);
        System.out.println("Average: "+ average);
    }
}
