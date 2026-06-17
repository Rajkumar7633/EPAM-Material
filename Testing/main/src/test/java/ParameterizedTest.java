import org.example.Test1.User;
import org.junit.jupiter.params.provider.*;

import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;


import static java.awt.AWTEventMulticaster.add;
import static org.junit.jupiter.api.Assertions.assertTrue;
public class ParameterizedTest {



    //IT is a Test allow you to run the same test login multiple times with different inputs
//
//    @org.junit.jupiter.params.ParameterizedTest
//    @CsvFileSource({
//            "2,2,4,",
//            "3,3,6",
//            "5,5,10"
//    })
//    void testAdd(int a ,int b, int result) {
//        assertEquals(result, add(a, b));
//    }

//    👉 Same logic, multiple inputs ✅

//    Why Parameterized Tests Matter (Senior Insight)
//
//✔ Reduce duplication
//✔ Improve readability
//✔ Easy to scale
//✔ Data-driven testing


//    @ValueSource (Simplest)

    // prvoide single parameter values
    @org.junit.jupiter.params.ParameterizedTest
    @ValueSource(ints = {2,4,6,8})
    void shouldBeEven(int number){
        assertTrue(number % 2 ==0);
    }
//👉 Only ONE parameter allowed



//    @CsvSource (Most Used in Real Projects)

    // Provide Multiple argument per test

    int add(int a, int b){
        return a + b;
    }

    @org.junit.jupiter.params.ParameterizedTest
    @CsvSource({
            "2,3,5",
            "4,5,9",
            "10,20,30"
    })
    void testadd(int a ,int b, int result){
        assertEquals(result, add(a, b));
    }


    //@MethodSource (MOST POWERFUL)
    // Provide test data from a method


    static Stream<Arguments> dataProvider(){
        return Stream.of(
               Arguments.of(2,3,5),
                Arguments.of(4,5,9),
                Arguments.of(10,20,30)
        );
    }
    @org.junit.jupiter.params.ParameterizedTest
    @MethodSource("dataProvider")
    void testAdd(int a, int b, int result) {
        assertEquals(result, a + b);
    }


}


