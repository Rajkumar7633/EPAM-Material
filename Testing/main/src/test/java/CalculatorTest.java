import org.example.Test1.Calculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class CalculatorTest {

    Calculator calc = new Calculator();

    @Test
    void shouldAddNumbers(){

        assertEquals(5, calc.add(2, 3));
    }


//    @Test
//    void shouldThrowExceptionDivideByZero(){
//        assertThrows(IllegalArgumentException.class, () ->{
//            calc.divide(10, 0);
//        });
//    }

    @Test
    void testLazyMessage(){
        assertEquals(5, 2 + 3, () -> "Calculation failed");
    }

    @BeforeEach
    void setup(){
        System.out.println("Runs before each test");
    }

    //Parameterized Testing include

    // Dynamic Testing
    @TestFactory
    Collection<DynamicTest> dynamicTests(){
        return List.of(
                DynamicTest.dynamicTest("test1", () -> assertTrue(true)),
                DynamicTest.dynamicTest("test1",() -> assertEquals(2, 1 +1))
        );
    }




}
