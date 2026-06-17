//Problem 3: Longest Consecutive Sequence
//Task:
//Given a list of integers, find the length of the longest sequence of consecutive numbers
// (regardless of order).
// Input : 100 4 200 1 3 2
// output : Length of longest consecutive sequence: 4

import java.util.Arrays;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class streamproblem3 {
    public  static  void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter integer seperated  by space");
        String input = sc.nextLine();
        Set<Integer> set = Arrays.stream(input.split("\\s+")).filter(s -> !s.isEmpty()).map(Integer::parseInt).collect(Collectors.toSet());
        int longest = set.stream().filter(num -> !set.contains(num - 1)).mapToInt(start -> {
            int length = 1;
            int current = start;
            while (set.contains(current + 1)) {
                current++;
                length++;
            }
            return length;

        })
                .max().orElse(0);
        System.out.println("Length  of longest consecutive sequence :"+ longest);
    }

        //
}
