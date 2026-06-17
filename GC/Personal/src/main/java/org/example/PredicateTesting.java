package org.example;

import java.util.function.Predicate;

public class PredicateTesting {

    private final Predicate<Integer> isElgible = age -> age >= 18;

    public boolean canVote(int age) {
        return isElgible.test(age);
    }
}

