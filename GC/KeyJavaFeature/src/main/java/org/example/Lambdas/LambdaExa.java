package org.example.Lambdas;

import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.Function;

public class LambdaExa {

    static void main(String[]args) {
        // No parameters
        Runnable r = () -> System.out.println("Hello!");
        r.run();

        // Single Parameters

        Consumer<String> print = s -> System.out.println(s);
        print.accept("Java Lambda");

        // Multiple Parameter

        Comparator<Integer> cmp = (a, b) -> a - b;
        System.out.println(cmp.compare(10,5));

        // Block Body

        Consumer<String> multiLine = name -> {

            String upper = name.toUpperCase();
            System.out.println("Original: "+ name);
            System.out.println("Upper: " + upper);
        };
        multiLine.accept("raj");

        // Return Statement Required in Block Body
        Function<Integer, Integer> square = n -> {
            return n * n;
        };

        System.out.println(square.apply(5));

        Runnable r1 = () -> {
            try {
                Thread.sleep(1000);
            }catch (InterruptedException e){
                e.printStackTrace();
            }
        };
        r1.run();



    }
}
