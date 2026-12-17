# Ticket Booking System - Software Testing Semester Project

Java 17 / Maven project using JUnit 5, Mockito and JaCoCo. Milestone 1 used constructor dependency injection and two documented Red-Green-Refactor cycles. Milestone 2 adds a pure `DiscountCalculator`, Input Space Partitioning, feasible pair-wise model and parameterized tests.

## Build and test

From the repository root with a working **Java 17 JDK** and Maven:

```bash
mvn clean test
```

On the team's Windows machines, if `mvn` is not on `PATH`, invoke the installed `mvn.cmd` with `JAVA_HOME` set to Java 17. The test-run scripts in the provided M2 preparation packages also try that local Maven path.

## Booking workflow

A `BookingRequest` has customer and event IDs, 1-5 tickets, positive per-ticket cents, customer type (`NEW`, `REGULAR`, `PREMIUM`), orders in the last year and newsletter subscription.

The discount calculator returns an integer percentage:

- 5% base discount for a valid customer.
- +2% for newsletter subscribers.
- +0%, +3%, or +5% for NEW, REGULAR or PREMIUM.
- +5% for 10 or more orders.
- Maximum discount **15%**.
- Reject negative orders, null customer type and NEW with 10 or more orders.

The amount sent to the payment gateway is:

```text
subtotalInCents = ticketQuantity * pricePerTicketInCents
finalAmountInCents = subtotalInCents - (subtotalInCents * percentage / 100)
```

The integer division truncates fractional cents; e.g., 505 cents with a 7% discount charges 470 cents. The constructor with the original four booking fields defaults to NEW/0/false for backwards compatibility.

## Testing and documentation

- `BookingManagerTest`: successful booking, saved fields and correct interaction sequence.
- `BookingManagerValidationTest`: parameterized invalid booking requests.
- `BookingManagerNullRequestTest`, `BookingManagerSoldOutTest`, `BookingManagerPaymentFailureTest`: M1 regression cases.
- `BookingManagerDiscountIntegrationTest`: discounted charge reaches `IPaymentGateway`.
- `DiscountCalculatorTest`: six feasible pair-wise rows plus focused invalid/constraint/cap tests.
- `docs/M2_ISP_PAIRWISE.md`: characteristics, disjoint/complete partitions, infeasibility and coverage justification.
- `docs/M2_REPORT_DRAFT.md`: cumulative report, to be finalized after actual test execution and M2 PR merge.

The old `docs/M1_REPORT_DRAFT.md` is retained as Milestone 1 historical evidence.

## Team contributions and AI use

The same GitHub repository is used for both milestones; each student should push genuine work under their own GitHub account. Material assistance from ChatGPT is disclosed in the cumulative report. Students must run, review and be able to explain/modify all submitted code and test cases.

## Submission

Prepare a single ZIP containing `repository.bundle`, `report.pdf`, and `submission-manifest.txt`. Material AI use may be recorded in a report appendix instead of a separate AI log. The ZIP and repository URL are submitted to the Milestone 2 Moodle activity.
