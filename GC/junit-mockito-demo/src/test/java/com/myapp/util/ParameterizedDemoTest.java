package com.myapp.util;

import com.myapp.model.Order;
import com.myapp.model.UserType;
import com.myapp.service.DiscountService;
import com.myapp.service.OrderService;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class ParameterizedDemoTest {

    private final DiscountService discountService = new DiscountService();
    private final OrderService orderService = new OrderService(null);

    // @ValueSource -- single value per invocation (strings)

    @ParameterizedTest(name = "Email [{0}] should be valid")
    @ValueSource(strings = {
            "alice@gmail.com",
            "bob@yahoo.co.in",
            "carol@company.org",
            "d.e.f@sub.domain.com"
    })
    void validEmail_passes(String email) {
        assertTrue(EmailValidator.isValid(email), email + " must be valid");
    }

    // @ValueSource with ints

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10, 100, Integer.MAX_VALUE})
    void positiveNumber_isPositive(int number) {
        assertTrue(number > 0);
    }

    // @NullSource + @EmptySource + @NullAndEmptySource

    @ParameterizedTest
    @NullSource
    void nullInput_throwsOrReturnsFalse(String email) {
        assertFalse(EmailValidator.isValid(email));
    }

    // @CsvSource -- multiple params: input + expected output

    @ParameterizedTest(name = "Discount: tier={0}, price={1} -> expected={2}")
    @CsvSource({
            "STANDARD, 100.0, 100.0",
            "PREMIUM, 100.0, 80.0",
            "VIP, 100.0, 60.0",
            "STANDARD, 0.0, 0.0",
            "VIP, 999.9, 599.94"
    })
    void applyDiscount_correctResult(String tier, double price, double expected) {
        double result = discountService.apply(UserType.valueOf(tier), price);
        assertEquals(expected, result, 0.01,
                tier + " user with price " + price + " should get " + expected);
    }

    // @MethodSource

    @ParameterizedTest(name = "Order {index}: {0} items -> total {1}")
    @MethodSource("provideOrderScenarios")
    void calculateTotal_correctResult(List<Double> prices, double expectedTotal) {
        Order order = new Order(prices);
        assertEquals(expectedTotal, orderService.calculateTotal(order), 0.01);
    }

    // Factory method: must be static, return Stream<Arguments>

    static Stream<Arguments> provideOrderScenarios() {
        return Stream.of(
                Arguments.of(List.of(10.0, 20.0), 30.0),
                Arguments.of(List.of(5.0, 5.0, 5.0), 15.0),
                Arguments.of(List.of(99.99), 99.99),
                Arguments.of(List.<Double>of(), 0.0),
                Arguments.of(List.of(0.01, 0.01), 0.02)
        );
    }
}
