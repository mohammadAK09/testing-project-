package edu.course.booking;

/** Booking details, extended in Milestone 2 with discount attributes. */
public record BookingRequest(
    String customerId,
    String eventId,
    int ticketQuantity,
    int pricePerTicketInCents,
    CustomerType customerType,
    int totalOrdersInLastYear,
    boolean subscribedToNewsletter
) {
    /** Keeps existing Milestone 1 test call sites compatible. */
    public BookingRequest(
            String customerId,
            String eventId,
            int ticketQuantity,
            int pricePerTicketInCents) {
        this(customerId, eventId, ticketQuantity, pricePerTicketInCents,
             CustomerType.NEW, 0, false);
    }
}
