package edu.course.booking;

public class DiscountCalculator {

    public int calculateDiscount(

            CustomerType customerType,

            int totalOrdersInLastYear,

            boolean subscribedToNewsletter) {

// Validate customer type

        if (customerType == null) {

            throw new IllegalArgumentException(

                    "Customer type cannot be null");

        }

// Validate order count

        if (totalOrdersInLastYear < 0) {

            throw new IllegalArgumentException(

                    "Order count cannot be negative");

        }

// NEW customers cannot have 10 or more orders

        if (customerType == CustomerType.NEW

                && totalOrdersInLastYear >= 10) {

            throw new IllegalArgumentException(

                    "NEW customers cannot have 10 or more orders");
        }

// Base discount

        int discount = 5;

// Newsletter bonus

        if (subscribedToNewsletter) {

            discount += 2;

        }

// Customer type bonus

        switch (customerType) {

            case NEW:

                discount += 0;

                break;


            case REGULAR:

                discount += 3;

                break;


            case PREMIUM:

                discount += 5;

                break;

        }

// Loyalty bonus

        if (totalOrdersInLastYear >= 10) {

            discount += 5;

        }

// Maximum discount is 15%

        return Math.min(discount, 15);

    }

}
