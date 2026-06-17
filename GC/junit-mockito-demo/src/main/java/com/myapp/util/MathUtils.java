package com.myapp.util;

public final class MathUtils {
    private MathUtils() {
    }

    public static int add(int a, int b) {
        return a + b;
    }

    public static int subtract(int a, int b) {
        return a - b;
    }

    public static int multiply(int a, int b) {
        return a * b;
    }

    public static int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Division by zero is not allowed");
        }
        return a / b;
    }

    public static boolean isEven(int number) {
        return number % 2 == 0;
    }

    public static long factorial(int number) {
        if (number < 0) {
            throw new IllegalArgumentException("Factorial is undefined for negative numbers");
        }
        long result = 1L;
        for (int i = 2; i <= number; i++) {
            result *= i;
        }
        return result;
    }
}

