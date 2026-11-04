package edu.course.booking;

public class BookingResult {

    private final boolean successful;

    private final String transactionId;

    private final String message;

    public BookingResult(boolean successful, String transactionId, String message) {

        this.successful = successful;

        this.transactionId = transactionId;

        this.message = message;

    }

    public boolean isSuccessful() {

        return successful;

    }

    public String getTransactionId() {

        return transactionId;

    }

    public String getMessage() {

        return message;

    }

}