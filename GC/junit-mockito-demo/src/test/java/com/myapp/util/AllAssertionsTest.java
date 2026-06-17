package com.myapp.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.myapp.util.MathUtils.divide;
import static org.junit.jupiter.api.Assertions.*;

public class AllAssertionsTest {

    // assertEquals / assertNotEquals

    @Test
    void testEquality() {
        int left = 40;
        int right = 2;
        String input = "HELLO";
        int expectedTotal = 100;

        assertEquals(42, left + right); // int equality
        assertEquals("hello", input.toLowerCase()); // String equality
        assertEquals(3.14, Math.PI, 0.01); // double with delta
        assertNotEquals(0, 42); // must NOT be equal
        assertNotEquals("", "hello");

        // with message (shown only on failure)
        assertEquals(expectedTotal, calculateTotal(), "Total should be 100 after applying all discounts");
    }

    // assertTrue / assertFalse

    @Test
    void testBooleans() {
        int a = getLeftValue();
        int b = getRightValue();
        String word = getWord();
        List<Integer> numbers = getNumbers();
        List<Integer> empty = getEmptyNumbers();

        assertTrue(a > b);
        assertTrue(word.startsWith("he"));
        assertTrue(numbers.contains(2));
        assertFalse(empty.contains(99));
    }

    // assertNull / assertNotNull

    @Test
    void testNullChecks() {
        String nothing = null;
        assertNull(nothing); // must be null
        assertNull(findUserByEmail("none@none.com"), "User with unknown email should return null");
        assertNotNull(findUserByEmail("alex@myapp.com"));
    }

    // assertSame / assertNotSame (reference equality ==)

    @Test
    void testReference() {
        String a = "hello";
        String b = sameReference(a);
        assertSame(a, b); // passes: a == b

        String c = new String(new char[]{'h', 'e', 'l', 'l', 'o'}); // different object, same value
        assertNotSame(a, c); // passes: a != c (different objects)

        assertEquals(a, c); // passes: a.equals(c) == true
    }

    // assertArrayEquals / assertIterableEquals
    @Test
    void testCollections() {
        int[] expected = {1, 2, 3};
        int[] actual = {1, 2, 3};
        assertArrayEquals(expected, actual); // element-by-element

        List<String> expList = List.of("a", "b", "c");
        List<String> actList = List.of("a", "b", "c");
        assertIterableEquals(expList, actList); // order-sensitive
    }

    // assertThrows -- exception testing
    @Test
    void testExceptionThrown() {
        // Basic: just check exception type
        assertThrows(IllegalArgumentException.class, () -> divide(10, 0));

        // Advanced: check exception type and message
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> {
                    throw new RuntimeException("User not found: 999");
                });
        assertTrue(ex.getMessage().contains("999"), "Exception message must contain the missing ID");
    }

    private int calculateTotal() {
        return 100;
    }

    private String findUserByEmail(String email) {
        if ("alex@myapp.com".equals(email)) {
            return "Alex";
        }
        return null;
    }

    private String sameReference(String value) {
        return value;
    }

    private int getLeftValue() {
        return 5;
    }

    private int getRightValue() {
        return 3;
    }

    private String getWord() {
        return "hello";
    }

    private List<Integer> getNumbers() {
        return List.of(1, 2, 3);
    }

    private List<Integer> getEmptyNumbers() {
        return List.of();
    }
}
