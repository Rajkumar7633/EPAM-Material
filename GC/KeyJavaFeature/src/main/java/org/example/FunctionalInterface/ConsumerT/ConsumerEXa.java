package org.example.FunctionalInterface.ConsumerT;


import java.util.function.Consumer;

// Retunr nothing   void accept (T t)
// Input  -> Action
public class ConsumerEXa {
    static void main() {
        Consumer<String> printer = System.out::println;
        printer.accept("Hello");
    }
}
