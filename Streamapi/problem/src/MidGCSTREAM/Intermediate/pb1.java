package MidGCSTREAM.Intermediate;

// find the sum of digit of a number

import java.util.stream.IntStream;

public class pb1 {

    public static void main(String[] args) {
        int number = 15;
        int sum = String.valueOf(number).chars().map(Character::getNumericValue).sum();
        System.out.println("Sum of Digits: "+ sum);

        // find the factorial of a number;

        int facorial = IntStream.rangeClosed(1, number).reduce(1, (a, b) -> a * b);
        System.out.println("Factorial: "+ facorial);
    }
}
