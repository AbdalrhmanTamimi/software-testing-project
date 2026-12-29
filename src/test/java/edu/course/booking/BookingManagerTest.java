package edu.course.booking;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)

class BookingManagerTest {

    @Mock

    private IPaymentGateway paymentGateway;

    @Mock

    private INotificationService notificationService;

    @Mock

    private IEventRepository eventRepository;

    private BookingManager bookingManager;

    @BeforeEach
    void setUp() {

        bookingManager = new BookingManager(

                paymentGateway,

                notificationService,

                eventRepository,

                new DiscountCalculator()

        );

    }

    @Test
    void successfulBooking() {

        BookingRequest request =

                new BookingRequest("C1", "E1", 2, 2500);


        when(eventRepository.isSoldOut("E1")).thenReturn(false);

        when(paymentGateway.processPayment(4750))

                .thenReturn("TX123");


        BookingResult result = bookingManager.book(request);

        assertTrue(result.isSuccessful());

        assertEquals("TX123", result.getTransactionId());

        verify(eventRepository, times(1)).isSoldOut("E1");

        verify(paymentGateway, times(1)).processPayment(4750);

        verify(eventRepository, times(1)).saveBooking(any(Booking.class));

        verify(notificationService, times(1))

                .sendConfirmation(any(Booking.class));

    }

    @Test
    void soldOutEvent() {

        BookingRequest request =

                new BookingRequest("C1", "E1", 2, 2500);

        when(eventRepository.isSoldOut("E1")).thenReturn(true);

        BookingResult result = bookingManager.book(request);

        assertFalse(result.isSuccessful());

        verify(eventRepository).isSoldOut("E1");

        verifyNoInteractions(paymentGateway, notificationService);

        verify(eventRepository, never()).saveBooking(any());

    }

    @Test
    void failedPayment() {

        BookingRequest request =
                new BookingRequest("C1", "E1", 2, 2500);

        when(eventRepository.isSoldOut("E1")).thenReturn(false);
        when(paymentGateway.processPayment(4750))
                .thenThrow(new PaymentFailedException("Payment declined"));

        assertThrows(PaymentFailedException.class,
                () -> bookingManager.book(request));

        verify(eventRepository).isSoldOut("E1");
        verify(paymentGateway).processPayment(4750);
        verify(eventRepository, never()).saveBooking(any());
        verifyNoInteractions(notificationService);
    }

    @Test
    void invalidRequest() {

        BookingRequest request =

                new BookingRequest(" ", "E1", 2, 2500);

        assertThrows(IllegalArgumentException.class,

                () -> bookingManager.book(request));

        verifyNoInteractions(

                paymentGateway,

                notificationService,

                eventRepository

        );

    }
    @ParameterizedTest

    @ValueSource(ints = {0, -1, 6, 10})

    void invalidTicketQuantity(int quantity) {

        BookingRequest request =

                new BookingRequest("C1", "E1", quantity, 2500);

        assertThrows(IllegalArgumentException.class,

                () -> bookingManager.book(request));

        verifyNoInteractions(

                paymentGateway,

                notificationService,

                eventRepository
        );

    }
    @ParameterizedTest

    @ValueSource(ints = {0, -1, -100})

    void invalidTicketPrice(int price) {

        BookingRequest request =

                new BookingRequest("C1", "E1", 2, price);

        assertThrows(IllegalArgumentException.class,

                () -> bookingManager.book(request));

        verifyNoInteractions(

                paymentGateway,

                notificationService,

                eventRepository
        );

    }
    @Test

    void invalidCustomerId() {

        BookingRequest request =

                new BookingRequest(null, "E1", 2, 2500);

        assertThrows(IllegalArgumentException.class,

                () -> bookingManager.book(request));

        verifyNoInteractions(

                paymentGateway,

                notificationService,

                eventRepository

        );

    }
    @Test

    void invalidEventId() {

        BookingRequest request =

                new BookingRequest("C1", " ", 2, 2500);

        assertThrows(IllegalArgumentException.class,

                () -> bookingManager.book(request));

        verifyNoInteractions(

                paymentGateway,

                notificationService,

                eventRepository
        );

    }
    @Test

    void nullBookingRequest() {

        assertThrows(IllegalArgumentException.class,

                () -> bookingManager.book(null));

        verifyNoInteractions(

                paymentGateway,

                notificationService,

                eventRepository
        );

    }
    @Test

    void successfulBookingSavesCorrectDetails() {

        BookingRequest request =

                new BookingRequest("C1", "E1", 2, 2500);

        when(eventRepository.isSoldOut("E1")).thenReturn(false);

        when(paymentGateway.processPayment(4750))

                .thenReturn("TX123");

        bookingManager.book(request);

        ArgumentCaptor<Booking> captor =

                ArgumentCaptor.forClass(Booking.class);

        verify(eventRepository).saveBooking(captor.capture());

        Booking savedBooking = captor.getValue();

        assertEquals("C1", savedBooking.getCustomerId());

        assertEquals("E1", savedBooking.getEventId());

        assertEquals(2, savedBooking.getTicketQuantity());

        assertEquals(4750, savedBooking.getTotalAmountInCents());

        assertEquals("TX123", savedBooking.getTransactionId());

    }
    @Test

    void paymentReturnsNullTransactionId() {

        BookingRequest request =
                new BookingRequest("C1", "E1", 2, 2500);

        when(eventRepository.isSoldOut("E1")).thenReturn(false);
        when(paymentGateway.processPayment(4750)).thenReturn(null);

        assertThrows(PaymentFailedException.class,
                () -> bookingManager.book(request));

        verify(eventRepository).isSoldOut("E1");
        verify(paymentGateway).processPayment(4750);
        verify(eventRepository, never()).saveBooking(any());
        verifyNoInteractions(notificationService);
    }
    @Test

    void rejectsBookingWhenTotalAmountOverflows() {



        BookingRequest request =

                new BookingRequest("C1", "E1", 2, Integer.MAX_VALUE);



        when(eventRepository.isSoldOut("E1")).thenReturn(false);



        assertThrows(IllegalArgumentException.class,

                () -> bookingManager.book(request));



        verifyNoInteractions(paymentGateway, notificationService);



        verify(eventRepository, never()).saveBooking(any());

    }
    @Test
    void rejectsNullCustomerTypeBeforeUsingDependencies() {
        BookingRequest request =
                new BookingRequest("C1", "E1", 2, 2500, null, 0, false);
        assertThrows(IllegalArgumentException.class,
                () -> bookingManager.book(request));
        verifyNoInteractions(paymentGateway, notificationService, eventRepository);
    }
    @Test
    void constructorRejectsNullDependencies() {
        DiscountCalculator calculator = new DiscountCalculator();

        assertThrows(NullPointerException.class, () -> new BookingManager(
                null, notificationService, eventRepository, calculator));
        assertThrows(NullPointerException.class, () -> new BookingManager(
                paymentGateway, null, eventRepository, calculator));
        assertThrows(NullPointerException.class, () -> new BookingManager(
                paymentGateway, notificationService, null, calculator));
        assertThrows(NullPointerException.class, () -> new BookingManager(
                paymentGateway, notificationService, eventRepository, null));
    }
    @ParameterizedTest
    @ValueSource(ints = {1, 5})
    void acceptsBoundaryTicketQuantities(int quantity) {
        when(eventRepository.isSoldOut("E1")).thenReturn(true);

        bookingManager.book(new BookingRequest("C1", "E1", quantity, 2500));

        verify(eventRepository).isSoldOut("E1");
    }
    }

