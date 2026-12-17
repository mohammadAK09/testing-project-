package edu.course.booking;

public class BookingManager {
    private final IPaymentGateway payment;
    private final INotificationService notification;
    private final IEventRepository repository;
    private final DiscountCalculator discountCalculator;

    public BookingManager(
            IPaymentGateway payment,
            INotificationService notification,
            IEventRepository repository) {
        this(payment, notification, repository, new DiscountCalculator());
    }

    public BookingManager(
            IPaymentGateway payment,
            INotificationService notification,
            IEventRepository repository,
            DiscountCalculator discountCalculator) {
        this.payment = payment;
        this.notification = notification;
        this.repository = repository;
        this.discountCalculator = discountCalculator;
    }

    public BookingResult book(BookingRequest request) {
        validateRequest(request);

        // Validate discount-related inputs before calling any external service.
        int discountPercentage = discountCalculator.calculateDiscountPercentage(
            request.customerType(),
            request.totalOrdersInLastYear(),
            request.subscribedToNewsletter());

        if (repository.isSoldOut(request.eventId())) {
            return new BookingResult(false, null);
        }

        long subtotalInCents = calculateSubtotal(request);
        long discountInCents = subtotalInCents * discountPercentage / 100;
        long finalAmountInCents = subtotalInCents - discountInCents;
        String transactionId = payment.processPayment(finalAmountInCents);

        Booking booking = new Booking(
            request.customerId(),
            request.eventId(),
            request.ticketQuantity(),
            finalAmountInCents,
            transactionId
        );

        repository.saveBooking(booking);
        notification.sendConfirmation(
            request.customerId(),
            request.eventId(),
            transactionId
        );

        return new BookingResult(true, transactionId);
    }

    private void validateRequest(BookingRequest request) {
        if (request == null ||
            request.customerId() == null ||
            request.customerId().isBlank() ||
            request.eventId() == null ||
            request.eventId().isBlank() ||
            request.ticketQuantity() < 1 ||
            request.ticketQuantity() > 5 ||
            request.pricePerTicketInCents() <= 0) {
            throw new IllegalArgumentException("Invalid booking request");
        }
    }

    private long calculateSubtotal(BookingRequest request) {
        return (long) request.ticketQuantity()
                * request.pricePerTicketInCents();
    }
}
