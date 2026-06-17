// Problem: Given a list of integers, use the Stream API to find the maximum value. If the list is empty, return -1. //5 12 7 3 9
import java.util.Scanner;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.*;

public class problem02 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter your integer here with space");

        String input  = sc.nextLine();

        List<Integer> list = Arrays.stream(input.split("\\s+")). filter(s -> !s.isEmpty()).map(Integer::parseInt).collect(Collectors.toList());

        int max = list.stream().max(Integer::compareTo).orElse(-1);

        System.out.println(max);


    }
}
