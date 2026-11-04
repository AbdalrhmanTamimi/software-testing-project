package edu.course.booking;

public interface IPaymentGateway {

    /**

     * Processes a payment.

     *

     * @param amountInCents payment amount in cents

     * @return non-blank transaction ID if payment succeeds

     * @throws PaymentFailedException if payment fails

     */

    String processPayment(int amountInCents);
}