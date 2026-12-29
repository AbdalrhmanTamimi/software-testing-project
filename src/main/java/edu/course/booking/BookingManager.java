package edu.course.booking;
import java.util.Objects;

public class BookingManager {

    private final IPaymentGateway paymentGateway;
    private final INotificationService notificationService;
    private final IEventRepository eventRepository;
    private final DiscountCalculator discountCalculator;

    public BookingManager(
            IPaymentGateway paymentGateway,
            INotificationService notificationService,
            IEventRepository eventRepository,
            DiscountCalculator discountCalculator) {

        this.paymentGateway = Objects.requireNonNull(paymentGateway);
        this.notificationService = Objects.requireNonNull(notificationService);
        this.eventRepository = Objects.requireNonNull(eventRepository);
        this.discountCalculator = Objects.requireNonNull(discountCalculator);
    }

    public BookingResult book(BookingRequest request) {
        validateRequest(request);

        // Calculate discount percentage (also validates the customer information)
        int discountPercentage = discountCalculator.calculateDiscount(
                request.getCustomerType(),
                request.getTotalOrdersInLastYear(),
                request.isSubscribedToNewsletter()
        );

        // Check availability
        if (eventRepository.isSoldOut(request.getEventId())) {
            return new BookingResult(false, null, "Event is sold out");
        }

        // Calculate subtotal
        int subtotalInCents;
        try {
            subtotalInCents = Math.multiplyExact(
                    request.getTicketQuantity(),
                    request.getPricePerTicketInCents()
            );
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Total amount is too large");
        }

        // Calculate final amount
        int discountInCents = (int) (((long) subtotalInCents * discountPercentage) / 100);
        int finalAmountInCents = subtotalInCents - discountInCents;

        // Process payment using final amount
        String transactionId = paymentGateway.processPayment(finalAmountInCents);

        if (transactionId == null || transactionId.isBlank()) {
            throw new PaymentFailedException("Payment failed");
        }

        Booking booking = new Booking(
                request.getCustomerId(),
                request.getEventId(),
                request.getTicketQuantity(),
                finalAmountInCents,
                transactionId
        );

        eventRepository.saveBooking(booking);
        notificationService.sendConfirmation(booking);

        return new BookingResult(true, transactionId, "Booking successful");
    }

    private void validateRequest(BookingRequest request) {
        if (request == null
                || request.getCustomerId() == null
                || request.getCustomerId().isBlank()
                || request.getEventId() == null
                || request.getEventId().isBlank()
                || request.getTicketQuantity() < 1
                || request.getTicketQuantity() > 5
                || request.getPricePerTicketInCents() <= 0) {

            throw new IllegalArgumentException("Invalid booking request");
        }
    }
}
