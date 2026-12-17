package edu.course.booking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class DiscountCalculatorTest {
    private final DiscountCalculator calculator = new DiscountCalculator();

    /** Six rows cover every feasible pair of valid input blocks. */
    @ParameterizedTest(name = "{index}: {0}, orders={1}, newsletter={2} -> {3}%")
    @CsvSource({
        "NEW,      0,  false,  5",
        "NEW,      9,  true,   7",
        "REGULAR,  9,  true,  10",
        "REGULAR, 10,  false, 13",
        "PREMIUM,  0,  false, 10",
        "PREMIUM, 10,  true,  15"
    })
    void coversAllFeasiblePairs(
            CustomerType customerType,
            int totalOrdersInLastYear,
            boolean subscribedToNewsletter,
            int expectedDiscountPercentage) {
        assertEquals(expectedDiscountPercentage,
            calculator.calculateDiscountPercentage(
                customerType, totalOrdersInLastYear, subscribedToNewsletter));
    }

    @Test
    void rejectsNullCustomerType() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateDiscountPercentage(null, 0, false));
    }

    @Test
    void rejectsNegativeOrderCount() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateDiscountPercentage(CustomerType.REGULAR, -1, true));
    }

    @Test
    void rejectsInfeasibleNewCustomerWithTenOrMoreOrders() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateDiscountPercentage(CustomerType.NEW, 10, false));
    }

    @Test
    void capsDiscountAtFifteenPercent() {
        // PREMIUM(5) + base(5) + loyalty(5) + newsletter(2) = 17 before cap.
        assertEquals(15,
            calculator.calculateDiscountPercentage(CustomerType.PREMIUM, 10, true));
    }
}
