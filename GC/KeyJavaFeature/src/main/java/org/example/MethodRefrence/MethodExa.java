package org.example.MethodRefrence;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.*;

public class MethodExa {

    public static void main(String[] args) {


        // Type 1 : Static Method Reference
        // Syntax:  ClassName::methodName

        Function<String, Integer> parseInt = Integer::parseInt;
        Function<Integer, Integer> abs = Math::abs;
        BiFunction<String, String, Integer> compare = String::compareTo;

        // Type 2: Instance Method Reference on a particular instance
        // Instance::method

        String prefix = "Hello";
        Function<String, String> greet = prefix::concat;
        System.out.println(greet.apply(" World"));
        PrintStream out = System.out;
        Consumer<String> print = out::println;
        print.accept("Method reference demo");

        // Type 3: Instance method reference on an arbitrary instance
        // syntax: ClassName::instanceMethod

        Function<String, String> upper = String::toUpperCase;
        Function<String, Integer> length = String::length;
        Predicate<String> isEmpty = String::isEmpty;
        BiPredicate<String, String> startsWith = String::startsWith;


        // Type 4: Constructor reference
        // ClassName::new

        Supplier<List<String>> listFactory = ArrayList::new;
        Function<String, User> userFactory = User::new;
        BiFunction<String, Integer, User> biUser = User::new;

        List<String> names = listFactory.get();
        names.add("Raj");

        User u1 = userFactory.apply("Anu");
        User u2 = biUser.apply("Vijay", 24);

        print.accept(upper.apply("java"));
        print.accept("length = " + length.apply("method"));
        print.accept("isEmpty = " + isEmpty.test(""));
        print.accept("startsWith = " + startsWith.test("hello", "he"));
        print.accept("compare = " + compare.apply("apple", "banana"));
        print.accept("parseInt + abs = " + abs.apply(parseInt.apply("-42")));
        print.accept("users: " + u1 + ", " + u2);

    }

    static class User {
        private final String name;
        private final int age;

        User(String name) {
            this(name, 0);
        }

        User(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public String toString() {
            return "User{name='" + name + "', age=" + age + "}";
        }
    }

}
