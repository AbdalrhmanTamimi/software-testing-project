# Software Testing Semester Project Report

## Cover Information

- Course:Software Testing
- Milestone:1
- Group number:
- Student names and IDs:ABDEL RAHMAN SALIM ALTAMIMI 2333504 \ DINA AKRAM MASHARQAH 2439746 \ SARA MHMOUD ALAQAILEH 2338978
- Repository URL:https://github.com/AbdalrhmanTamimi/software-testing-project
- Final commit hash:02efb6af7fe8506f2c0c7262cafd6a5e8b803542

## 1. System and Test Scope

The Ticket Booking System is a Java-based application that manages ticket booking requests. The implemented scope includes request validation, event availability checking, payment processing through an interface, booking storage through a repository interface, and confirmation notifications through a notification service interface.

The system validates customer IDs, event IDs, ticket quantities, and ticket prices. It calculates the total booking amount in cents and handles successful bookings, sold-out events, and payment failures.

The project focuses on the core booking logic and automated unit testing. A graphical user interface, database integration, REST API, and real external payment or notification services are intentionally excluded from this milestone.

## 2. Milestone 1: Design and Testability

The system was designed using separate classes and interfaces to make the code easier to understand, maintain, and test.

The main class is BookingManager, which controls the booking process. It uses three interfaces: IPaymentGateway, INotificationService, and IEventRepository.

Constructor Dependency Injection is used to pass these dependencies to BookingManager when an object is created. This makes testing easier because we can use Mockito to create mock objects instead of connecting to real payment, notification, or database services.

With this design, we can test different situations, such as successful bookings, sold-out events, invalid requests, and payment failures, without depending on external systems.

## 3. Milestone 1: TDD Evidence

For at least two behaviors, record the relevant commit hashes and briefly explain the Red, Green, and Refactor stages.

### Behavior 1

- Red commit:No separate Red commit was recorded.
- Green commit: 674fc6d
- Refactor commit, if applicable: 3c991b5
- Short explanation:A test was added to verify that the system rejects bookings when the total ticket amount exceeds the maximum integer value. The test initially failed when using the original calculation. The implementation was updated using Math.multiplyExact() to detect overflow, and the test passed. The code was then refactored to improve the calculation.


### Behavior 2

- Red commit:No separate Red commit was recorded.
- Green commit:6b186cc
- Refactor commit, if applicable:No separate Refactor commit was recorded.
- Short explanation: A test was written to check how the system handles payment failures. The implementation ensures that unsuccessful payments do not result in completed bookings. The test and implementation were included in the project commit.

## 4. Limitation of Mocking

Mocking is useful for testing individual components, but it may not detect problems in the integration between real components. For example, a mocked payment gateway may work correctly in tests while the real payment service may fail.

## 5. Milestone 2: Input Space Model

The input space model is based on the booking request. We identified the following characteristics:

Characteristic 1: Customer ID

Valid block: Non-empty customer ID.
Invalid block: Empty or null customer ID.
Characteristic 2: Ticket Quantity

Valid block: Positive integer (1 or more).
Invalid block: Zero or negative number.
Boundary: 1 ticket.
Characteristic 3: Ticket Price

Valid block: Positive price.
Invalid block: Zero or negative price.
Boundary: 0 and the smallest positive price.
Completeness and Disjointness:

The blocks cover all possible inputs for each characteristic. Each input belongs to only one block, so the blocks are complete and disjoint.

## 6. Constraints and Infeasible Combinations

The booking request must satisfy the following constraints:

Customer ID must not be empty or null.
Ticket quantity must be greater than zero.
Ticket price must be greater than zero.
A booking can only be completed if enough tickets are available.
Payment must be successful before the booking is confirmed.
Invalid inputs are rejected by the system, while unavailable tickets or failed payments result in an unsuccessful booking.

Infeasible combinations are excluded from the test set because they cannot represent valid booking requests.

## 7. Pair-Wise Test Set
We use pair-wise testing to cover different combinations of input values with a small number of test cases.

Test Case 1:

Customer ID: Valid
Ticket Quantity: 1
Ticket Price: Positive
Expected Result: Valid request.
Test Case 2:

Customer ID: Valid
Ticket Quantity: 2
Ticket Price: Zero
Expected Result: Invalid request.
Test Case 3:

Customer ID: Empty
Ticket Quantity: 1
Ticket Price: Positive
Expected Result: Invalid request.
Test Case 4:

Customer ID: Empty
Ticket Quantity: 2
Ticket Price: Zero
Expected Result: Invalid request.
Test Case 5:

Customer ID: Valid
Ticket Quantity: 0
Ticket Price: Positive
Expected Result: Invalid request.
Test Case 6:

Customer ID: Valid
Ticket Quantity: 2
Ticket Price: Negative
Expected Result: Invalid request.
These test cases cover different pairs of input values and reduce repeated combinations. Invalid inputs are included to check the validation logic.

## 8. Limitation of Pair-Wise Testing

Pair-wise testing does not guarantee that all possible combinations of inputs will be tested. Some defects may only appear when three or more input conditions occur together.

## 9. Team Contribution Matrix

ABDEL RAHMAN

Worked on the booking system, core functionality, project setup, running tests, and preparing test evidence

DINA 

Worked on unit testing using JUnit and reviewing test results.

SARA

Worked on input space modeling, pair-wise testing, and project documentation.

All team members participated in reviewing and improving the project.

## Appendix A: AI Use Log

AI Tool Used: ChatGPT

Purpose of Use:
Understanding TDD concepts and testing stages.
Getting help with project documentation.
Improving explanations of input space modeling and pair-wise testing.
How AI Assistance Was Used:

ChatGPT was used as a supporting tool to understand concepts and improve documentation. The team reviewed the suggestions and made the final decisions. The project implementation and testing results were reviewed by the team.
