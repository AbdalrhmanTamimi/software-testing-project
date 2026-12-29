package edu.course.booking;


import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;

import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class DiscountCalculatorTest {

    private final DiscountCalculator calculator =

            new DiscountCalculator();

// Pair-wise testing: all feasible pairs

    @ParameterizedTest

    @CsvSource({

            "NEW, 0, false, 5",

            "NEW, 5, true, 7",

            "REGULAR, 5, false, 8",

            "REGULAR, 10, true, 15",

            "PREMIUM, 5, true, 12",

            "PREMIUM, 10, false, 15"

    })

    void shouldCalculateDiscountForPairwiseCases(

            CustomerType customerType,

            int orders,

            boolean subscribed,

            int expectedDiscount) {

        int actualDiscount = calculator.calculateDiscount(

                customerType,

                orders,

                subscribed

        );

        assertEquals(expectedDiscount, actualDiscount);

    }
// Invalid: negative order count

    @Test

    void shouldRejectNegativeOrderCount() {

        assertThrows(IllegalArgumentException.class,

                () -> calculator.calculateDiscount(

                        CustomerType.REGULAR,

                        -1,

                        false

                ));

    }
// Invalid: null customer type

    @Test

    void shouldRejectNullCustomerType() {

        assertThrows(IllegalArgumentException.class,

                () -> calculator.calculateDiscount(

                        null,

                        5,

                        false

                ));

    }

// Infeasible: NEW customer with 10 or more orders

    @Test

    void shouldRejectNewCustomerWithTenOrMoreOrders() {

        assertThrows(IllegalArgumentException.class,

                () -> calculator.calculateDiscount(

                        CustomerType.NEW,

                        10,

                        false

                ));

    }

// Maximum discount must not exceed 15%

    @Test

    void shouldLimitDiscountToFifteenPercent() {


        int actualDiscount = calculator.calculateDiscount(

                CustomerType.PREMIUM,

                10,

                true

        );


        assertEquals(15, actualDiscount);

    }
@Test
    void loyaltyBonusStartsAtTenOrders() {
        DiscountCalculator calculator = new DiscountCalculator();

        assertEquals(8, calculator.calculateDiscount(CustomerType.REGULAR, 9, false));
        assertEquals(13, calculator.calculateDiscount(CustomerType.REGULAR, 10, false));
    }
}
