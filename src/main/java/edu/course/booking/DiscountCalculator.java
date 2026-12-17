package edu.course.booking;

/** Pure discount policy: returns an integer percentage from 0 to 15. */
public class DiscountCalculator {

    public int calculateDiscountPercentage(
            CustomerType customerType,
            int totalOrdersInLastYear,
            boolean subscribedToNewsletter) {

        if (customerType == null) {
            throw new IllegalArgumentException("Customer type must not be null");
        }
        if (totalOrdersInLastYear < 0) {
            throw new IllegalArgumentException("Order count must not be negative");
        }
        if (customerType == CustomerType.NEW && totalOrdersInLastYear >= 10) {
            throw new IllegalArgumentException(
                    "NEW customer with 10 or more orders is infeasible");
        }

        int discount = 5;
        if (subscribedToNewsletter) {
            discount += 2;
        }

        switch (customerType) {
            case NEW -> { /* no customer-type bonus */ }
            case REGULAR -> discount += 3;
            case PREMIUM -> discount += 5;
        }

        if (totalOrdersInLastYear >= 10) {
            discount += 5;
        }
        return Math.min(discount, 15);
    }
}
