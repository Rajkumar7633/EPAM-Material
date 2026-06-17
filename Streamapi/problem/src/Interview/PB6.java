package Interview;

import java.util.function.Predicate;
//import org.junit.jupiter.api.Test;
//import java.util.function.Predicate;
//import static org.junit.jupiter.api.Assertions.*;

public class PB6 {

    public static void main(String[] args) {
        Predicate<Integer> isEven = n -> n % 2 ==0;
        System.out.println(isEven.test(10));
        System.out.println(isEven.test(5));

        //Mulitple Condition
        Predicate<Integer> greaterthan5 = n -> n > 5;
        Predicate<Integer> even = n -> n % 2 ==0;

        Predicate<Integer> result = greaterthan5.and(even);
        System.out.println(result.test(8));
        System.out.println(result.test(3));


        // Testing Test Predict using assert

//        @Test
//        void testisEven(){
//            Predicate<Integer> isEvens = n -> n % 2 ==0;
//            assertTrue(isEvens.test(10));
//            assertFalse(isEvens.test(7));
//        }
    }
}
