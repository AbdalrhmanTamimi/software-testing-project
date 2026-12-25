package edu.course.booking;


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


        this.paymentGateway = paymentGateway;

        this.notificationService = notificationService;

        this.eventRepository = eventRepository;

        this.discountCalculator = discountCalculator;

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

// Calculate discount percentage

        discountPercentage = discountCalculator.calculateDiscount(

                request.getCustomerType(),

                request.getTotalOrdersInLastYear(),

                request.isSubscribedToNewsletter()

        );

// Calculate discount amount

        int discountInCents = (int) (

                ((long) subtotalInCents * discountPercentage) / 100

        );

// Calculate final amount

        int finalAmountInCents = subtotalInCents - discountInCents;

// Process payment using final amount

        String transactionId =

                paymentGateway.processPayment(finalAmountInCents);


        if (transactionId == null || transactionId.isBlank()) {

            throw new PaymentFailedException("Payment failed");

        }

// Create booking

        Booking booking = new Booking(

                request.getCustomerId(),

                request.getEventId(),

                request.getTicketQuantity(),

                finalAmountInCents,

                transactionId

        );

        eventRepository.saveBooking(booking);

// Send confirmation

        notificationService.sendConfirmation(booking);

        return new BookingResult(

                true,

                transactionId,

                "Booking successful"

        );

    }

}