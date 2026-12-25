# Ticket Booking System

Semester project for Software Testing (2010031410), The Hashemite University. It applies Test-Driven Development, test doubles with Mockito, Input Space Partitioning, pair-wise testing and parameterized testing.

## Team

- Abdel Rahman Salim Altamimi (2333504)
- Dina Akram Masharqah (2439746)
- Sara Mhmoud Alaqaileh (2338978)

## Requirements

- Java 17 or later
- Maven 3.9 or later
- Git

## Build and test

```bash
mvn clean test
```

A JaCoCo coverage report is generated at `target/site/jacoco/index.html`.

## Design

`BookingManager` receives its collaborators through constructor injection:

- `IPaymentGateway`: processes the payment and returns a transaction ID
- `INotificationService`: sends the booking confirmation
- `IEventRepository`: checks whether an event is sold out and saves bookings
- `DiscountCalculator`: returns the discount percentage

### Booking flow

1. Validate the request: non-blank customer and event IDs, 1 to 5 tickets, positive price. An invalid request throws `IllegalArgumentException`.
2. If the event is sold out, return an unsuccessful result.
3. Calculate the subtotal, discount and final amount in cents. A subtotal that overflows `int` is rejected.
4. Charge the final amount. A failed payment raises `PaymentFailedException`.
5. Save the booking, send the confirmation and return the transaction ID.

## Discount rules

| Rule | Discount |
|---|---|
| Base | 5% |
| Newsletter subscriber | +2% |
| NEW / REGULAR / PREMIUM | +0% / +3% / +5% |
| 10 or more orders in the last year | +5% |
| Maximum total | 15% |

A null customer type, a negative order count, or a NEW customer with 10 or more orders throws `IllegalArgumentException`.

The discount amount uses integer division: `subtotal * percentage / 100`.

## Tests

- `BookingManagerTest`: success, invalid requests, sold-out events, failed payments, saved booking details, overflow and the discounted payment amount
- `DiscountCalculatorTest`: six pair-wise cases in one parameterized test, invalid inputs, the infeasible combination and the 15% cap
- `EvenNumberCheckerTest`: the example test from the course starter

## Project layout

- `src/main/java/edu/course/booking/`: production code
- `src/test/java/edu/course/booking/`: tests
- `docs/`: course guides and templates
