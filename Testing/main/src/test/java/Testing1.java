import org.example.Test1.Calculator;
import org.example.Test1.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Testing1 {

    Calculator calc = new Calculator();


//    Tests must NOT depend on each other
//    static int counter =0;

//    @Test
//    void testA(){
//        counter++; // 0
//    }
//
//    @Test()
//    void testB(){
//        assertEquals(0, counter);
//    }

//   Repeatability — Same input must always produce same output


    //BAD: Depends on real clock (fails on weekends / outside hours)
//    @Test
//    void badTest(){
//        assertTrue(service.isBusinessHour());
//    }

    // GOOD: pass fixed time — fully deterministic
//    @Test void goodTest() {
//        LocalTime time = LocalTime.of(10, 30);
//        assertTrue(service.isBusinessHour(time));
//    }

    @Test
    void testAddNumbers() {
// ARRANGE: set up the object under test and input data
        Calculator calc = new Calculator();
// ACT: call the method being tested
        int result = calc.add(3, 4);
// ASSERT: verify the outcome
        assertEquals(7, result);
    }

    // @DisplayName - Readable test names in report
    @Test
    @DisplayName("Calculator should return o when dividing 0 by any number")
    void testDivideZero(){
        assertEquals(0 , calc.divide(0, 99));
    }

//    @Nested - Group related tests in inner class
//@Nested
//@DisplayName("When user is logged in")
//class LoggedInTests {
//    @BeforeEach
//    void setUp() { user.login(); }
//    @Test void canViewProfile() { assertTrue(user.canViewProfile()); }
//    @Test void canPostComment() { assertTrue(user.canPost()); }
//}

//    @Test
//    void testAssertEquals() {
//        assertEquals(10, calc.add(6,4));
//        assertEquals("HELLO","hello".toUpperCase());
////        assertEquals(3.14, calc.getPi(), 0.0001); // double : 3rd arg = tolerance
//        assertEquals(42, calc.multiply(6,7), "6 * 7 should equals 42");
//        assertEquals(0, calc.add(2,3));
//    }

@Test
void testBooleans() {
    List<String> names = List.of("Alice", "Bob");
    assertTrue(names.contains("Alice"));
    assertFalse(names.isEmpty());
    assertTrue(names.size() == 2);
// lazy message: only evaluated when assertion fails (efficient)
    assertTrue(names.size() > 0,
            () -> "Expected non-empty but got: " + names);
}
//@Test
//    void testNullChecks() {
//        UserRepository repo = new UserRepository();
//        assertNull(repo.findById(999L), // non-existent user
//                "Non-existent user should return null");
//        repo.save(new User(1L, "Alice"));
//        assertNotNull(repo.findById(1L), // saved user must exist
//                "Saved user should be findable");
//    }



}
