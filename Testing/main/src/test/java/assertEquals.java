import org.example.Test1.Calculator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class assertEquals {


    @Test
    void shouldAddNumber(){
        Calculator cal = new Calculator();

        assertEquals(5, cal.add(2, 3), "Equal");
    }


    void shouldNotEqual(){
        Calculator calc = new Calculator();

        assertNotEquals(6, calc.add(2, 3), "Not Equals");
    }

    @Test
    void shouldReturnTrueForEvenNumber(){
        Calculator calc = new Calculator();

        assertTrue(calc.isEven(4));
    }

    @Test
    void shouldReturnFalseForOddNumber(){
        Calculator calc = new Calculator();
        assertFalse(calc.isEven(5));
    }

    @Test
    void shouldReturnNull(){
        Calculator calc = new Calculator();
        assertNull(calc
                .getName());
    }

    @Test
    void shouldNotReturnNull() {
        String name = "Raj";
        assertNotNull(name);
    }
}
