package edu.course.booking;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BookingManagerDiscountIntegrationTest {

    @Test
    void paymentReceivesFinalDiscountedAmountWithIntegerCentTruncation() {
        // 505 cents at 7% = floor(35.35) = 35 cents discount, final 470.
        BookingRequest request = new BookingRequest(
            "C101", "E101", 1, 505, CustomerType.NEW, 0, true);

        IPaymentGateway payment = mock(IPaymentGateway.class);
        INotificationService notification = mock(INotificationService.class);
        IEventRepository repository = mock(IEventRepository.class);

        when(repository.isSoldOut("E101")).thenReturn(false);
        when(payment.processPayment(470L)).thenReturn("TX470");

        BookingManager manager = new BookingManager(payment, notification, repository);
        BookingResult result = manager.book(request);

        assertTrue(result.success());
        assertEquals("TX470", result.transactionId());
        verify(payment, times(1)).processPayment(470L);

        ArgumentCaptor<Booking> saved = ArgumentCaptor.forClass(Booking.class);
        verify(repository, times(1)).saveBooking(saved.capture());
        assertEquals(470L, saved.getValue().totalAmountInCents());
        verify(repository, times(1)).isSoldOut("E101");
        verify(notification, times(1)).sendConfirmation("C101", "E101", "TX470");
        verifyNoMoreInteractions(repository, payment, notification);
    }
}
