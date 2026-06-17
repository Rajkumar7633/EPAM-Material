package org.example.FunctionalInterface.Predicate;

import java.util.List;
import java.util.function.Predicate;

public class PredicateEX {

    static void main() {
        Predicate<Integer>  isEven = n -> n % 2 ==0;
        System.out.println(isEven.test(10));

        // Predicate Chaining
        Predicate<String> isLong = s -> s.length() > 5;
        Predicate<String> notBlank = s -> !s.isBlank();
        Predicate<String> valid = isLong.and(notBlank);

        System.out.println(valid.test("Java8"));
    }
}
