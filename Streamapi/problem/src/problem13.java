//Q13) Given a list of integers, check whether the list contains at least one prime number.
import  java.util.*;
import java.util.stream.Collectors;

public class problem13 {

    public static boolean isPrime(int n){
        if(n<=1) return false;
        for(int i = 2;i * i<=n;i++){
            if(n % i ==0) return  false;
        }
        return  true;
    }

    public static void main(String[] args) {
        List<Integer> list = Arrays.asList(2, 3,7,9,10);

        boolean ch = list.stream().anyMatch(problem13::isPrime);
        System.out.println(ch);
    }
}