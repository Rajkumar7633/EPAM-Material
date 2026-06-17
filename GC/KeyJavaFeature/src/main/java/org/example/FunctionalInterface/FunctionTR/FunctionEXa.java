package org.example.FunctionalInterface.FunctionTR;

import java.util.function.Function;

public class FunctionEXa {

    static void main() {
        Function<String, Integer> length = String::length;
        System.out.println(length.apply("Java"));


        // Function Chaining
        // andThen() left to right

        Function<String, String> trim = String::trim;
        Function<String , String>  upper = String::toUpperCase;
        Function<String, String> process = trim.andThen(upper);

        System.out.println(process.apply(" Java "));


    }


}
