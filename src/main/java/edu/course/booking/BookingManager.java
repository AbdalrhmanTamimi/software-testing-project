package edu.course.booking;

public class BookingManager {

    private final IPaymentGateway paymentGateway;

    private final INotificationService notificationService;

    private final IEventRepository eventRepository;

    public BookingManager(

            IPaymentGateway paymentGateway,

            INotificationService notificationService,

            IEventRepository eventRepository) {

        this.paymentGateway = paymentGateway;

        this.notificationService = notificationService;

        this.eventRepository = eventRepository;

    }

    public BookingResult book(BookingRequest request) {

        // Validate request

        if (request == null ||

                request.getCustomerId() == null ||

                request.getCustomerId().isBlank() ||

                request.getEventId() == null ||

                request.getEventId().isBlank() ||

                request.getTicketQuantity() < 1 ||

                request.getTicketQuantity() > 5 ||

                request.getPricePerTicketInCents() <= 0) {

            throw new IllegalArgumentException("Invalid booking request");

        }

        // Check availability

        if (eventRepository.isSoldOut(request.getEventId())) {

            return new BookingResult(false, null, "Event is sold out");

        }

        // Calculate total amount

        int totalAmount;


        try {

            totalAmount = Math.multiplyExact(

                    request.getTicketQuantity(),

                    request.getPricePerTicketInCents()

            );

        } catch (ArithmeticException e) {

            throw new IllegalArgumentException("Total amount is too large");

        }


        // Process payment

        String transactionId =

                paymentGateway.processPayment( totalAmount);

        if (transactionId == null || transactionId.isBlank()) {

            throw new PaymentFailedException("Payment failed");

        }

        Booking booking = new Booking(

                request.getCustomerId(),

                request.getEventId(),

                request.getTicketQuantity(),

                totalAmount,

                transactionId

        );

        eventRepository.saveBooking(booking);


        notificationService.sendConfirmation(booking);

        return new BookingResult(

                true,

                transactionId,

                "Booking successful"

        );

    }

}