package org.example.FunctionalInterface.SupplierF;

import java.util.function.Supplier;

public class SupplierEXa {

    static void main() {
        Supplier<String> message = () -> "Hello";

        System.out.println(message.get());
    }
}
