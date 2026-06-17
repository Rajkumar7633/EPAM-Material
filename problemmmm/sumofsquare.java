// Sum of Squares
// Problem:
// Given a list of integers, use the Stream API to calculate the sum of the squares of all odd numbers.
// input : 1 2 3 4 5
// output : Sum of squares of odd numbers: 35

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class sumofsquare {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String input = sc.nextLine();
int num = Arrays.stream(input.split("\\s+")).filter(s -> !s.isEmpty()).mapToInt(Integer::parseInt).filter(n -> n % 2 != 0).map(n -> n * n).sum();
System.out.println("Sum of squares of odd numbers :"+num);
    }
    
}
