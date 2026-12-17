# Software Testing Semester Project - Final Cumulative Report (Milestone 2)

**Course:** Software Testing (2010031410)  
**System:** Ticket Booking System  
**Milestone:** 2  
**Team:** Moath Abd Salam Bani Fadel (2334657, `Moath-c`); Mohammad Omar Abu Khorj (2332768, `mohammadAK09`)  
**Repository:** https://github.com/mohammadAK09/testing-project-  
**Final submission commit:** To be populated after final merge.  
**Last successful test run of final Milestone 2 commit:** To be verified by the team.  
**Group number:** Not applicable; instructor confirmed no number was assigned.

## 1. System Overview and Test Scope

The system uses Java 17, Maven, JUnit 5 and Mockito to exercise a ticket-booking workflow without a real database, payment provider or notification service. Milestone 1 covered successful booking, input validation, sold-out events and failed payments. Milestone 2 retains those behaviors and adds a model-driven customer-discount policy. No GUI or external integration is required.

A valid booking request provides the customer ID, event ID, quantity (1-5), positive per-ticket price, customer type, yearly order count, and newsletter subscription. `BookingManager` checks the request and discount inputs, checks availability, calculates a discounted charge, calls the payment gateway, saves the booking on successful payment, sends confirmation, and returns the transaction ID. Invalid inputs must be rejected before external service calls.

## 2. Milestone 1 Design, Testability and Regression Suite

`BookingManager` receives `IPaymentGateway`, `INotificationService`, and `IEventRepository` via constructor dependency injection. Mockito mocks allow the tests to control the sold-out response, payment success/failure and the observable interactions. `BookingRequest`, `Booking`, and `BookingResult` are small immutable records. In M2, the request includes `CustomerType` (`NEW`, `REGULAR`, `PREMIUM`), `totalOrdersInLastYear`, and `subscribedToNewsletter`. The four-argument constructor remains for compatibility with the M1 test call sites; its default is `NEW`, zero orders, not subscribed, so the expected charge becomes 95% of the former subtotal.

The regression checks from M1 remain: a valid booking uses the correct repository/payment/notification sequence; invalid customer ID, event ID, quantity or price causes `IllegalArgumentException` without dependency interactions; null requests are rejected; sold-out bookings never charge or save; and payment exceptions do not cause a save or confirmation. The original successful-booking and failed-payment tests update their expected payment amount from 5000 to 4750 cents because even a valid NEW non-subscriber now receives the mandatory 5% base discount.

### Prior Red-Green-Refactor evidence (preserved in Git history)

**Behavior A - successful booking.** RED commits `036cd3d` and `b3315ff`; GREEN `b7ff9e2`; REFACTOR `0d3a1f4`. A failing test and scaffold preceded the working workflow. Price calculation was then extracted without changing the intended booking outcome. Test assertions were subsequently strengthened in `c737a0d` to capture stored booking fields and verify the order of interactions.

**Behavior B - invalid request validation.** RED `b2c2a54`; GREEN `c04f75a`; REFACTOR `db672d7`. Ten parameterized invalid inputs initially failed after integration of production classes. Implementing validation made them pass and extracting `validateRequest()` preserved passing tests.

These are real M1 commits; no artificial M2 TDD commits are claimed. The M2 discount unit tests and source changes must be checked against the final committed history.

### Mocking limitation

Mocks verify interactions with programmable test doubles, not actual persistence, transaction processing, network behavior, or notification delivery. Therefore passing unit tests cannot prove that external systems will integrate correctly, and code coverage is not a substitute for checking expected behavior.

## 3. Milestone 2: Discount Policy and Booking Integration

`DiscountCalculator.calculateDiscountPercentage(customerType, totalOrdersInLastYear, subscribedToNewsletter)` returns an integer percentage. The rule calculation starts at 5%, adds 2% for a newsletter subscription, adds a customer-type bonus (NEW 0%, REGULAR 3%, PREMIUM 5%), adds 5% for 10+ orders, then caps the percentage at 15%.

A null customer type or negative order count throws `IllegalArgumentException`. The combination of `NEW` and 10+ orders is explicitly infeasible and also throws. The discount-input checks happen before the booking interacts with external repository/payment/notification services.

`BookingManager` computes integer-cent amounts with `long` intermediate values:

```text
subtotalInCents = (long) ticketQuantity * pricePerTicketInCents
percentage = DiscountCalculator.calculateDiscountPercentage(...)
discountInCents = subtotalInCents * percentage / 100
finalAmountInCents = subtotalInCents - discountInCents
paymentGateway.processPayment(finalAmountInCents)
```

Java integer division discards fractional cents. A focused BookingManager test uses 505 cents with a 7% discount: `505 * 7 / 100 = 35` cents, resulting in a **470-cent** payment. The saved `Booking.totalAmountInCents` is the final charged amount, not the original subtotal.

## 4. Input Space Partitioning (ISP)

The model contains three characteristics with disjoint and complete blocks:

| Characteristic | Blocks | Validity |
|---|---|---|
| Customer type | `NEW`, `REGULAR`, `PREMIUM`, `null` | The three enum values are valid; null is invalid |
| Orders in last year | Negative (`<0`), low (`0-9`), loyal (`>=10`) | Negative invalid; loyal infeasible for NEW |
| Newsletter subscription | `false`, `true` | Both valid |

Each block partitions a whole input domain without overlap: the enum has its three defined values and null, order counts divide all integers at 0 and 10, and a primitive boolean is either true or false. The valid pair-wise suite uses only the valid customer type, nonnegative count blocks and two subscription states. Invalid values are covered with separate focused tests.

Boundary examples: -1 (invalid), 0 and 9 (non-loyal), 10 (loyal). A NEW customer with any order count >=10 is infeasible, regardless of newsletter subscription.

## 5. Constraint and Infeasible Combinations

Without constraints, the **valid-block** Cartesian product has `3 customer types * 2 order blocks * 2 subscriptions = 12` combinations. The constraint `NEW x orders>=10` removes two: `NEW/loyal/false` and `NEW/loyal/true`, leaving 10 feasible full combinations. We exclude these two combinations rather than pretending that they are valid discount scenarios. We test the infeasible rule explicitly using `assertThrows(IllegalArgumentException.class, ...)`. Null customer type and negative counts likewise cause exceptions and do not participate in feasible pair coverage.

## 6. Final Pair-Wise Model and Automation

| Row | Customer type | Orders | Block | Newsletter | Expected discount |
|---|---|---:|---|---|---:|
| P01 | NEW | 0 | 0-9 | false | 5% |
| P02 | NEW | 9 | 0-9 | true | 7% |
| P03 | REGULAR | 9 | 0-9 | true | 10% |
| P04 | REGULAR | 10 | >=10 | false | 13% |
| P05 | PREMIUM | 0 | 0-9 | false | 10% |
| P06 | PREMIUM | 10 | >=10 | true | 15% |

P06 exercises the 15% cap, because the uncapped total is `5+2+5+5=17%`. A separate focused cap assertion reinforces that result.

**Feasible pair coverage:** For type x order range, five pairs are feasible; for type x newsletter, all six pairs are feasible; for order range x newsletter, all four pairs are feasible. The six rows above cover **all 15 feasible pairs**. Six rows are also minimal: the type x newsletter dimension has six pairs, and each row covers exactly one such pair. Dropping any row would lose a required type/newsletter pair. The chosen representatives include boundary values 0, 9 and 10, and avoid the two infeasible NEW/loyal combinations.

One JUnit 5 `@ParameterizedTest` with `@CsvSource` executes the six rows from `DiscountCalculatorTest`. Additional focused JUnit tests reject null type, negative order count, and NEW with at least 10 orders, and verify the 15% cap. `BookingManagerDiscountIntegrationTest` verifies that the payment gateway is called with **470** cents for the 505-cent/7% example. This is the focused booking integration test requested by Section 7.3; a separate full integration suite is not required.

## 7. Limitation of Pair-Wise Testing

Pair-wise coverage targets interactions between **two** characteristics and therefore can miss defects that require a particular combination of three or more characteristics. It also cannot cover every numeric order count, all boundaries beyond the selected representatives, or the actual behavior of external services. The supplemental negative, cap, rounding and booking-payment tests reduce those risks, but do not prove the implementation is free of all defects.

## 8. Test Verification and Reproducibility

Run `mvn clean test` with Java 17 in the root of the repository. JUnit 5 executes the parameterized model rows and focused tests; Mockito checks booking interactions; JaCoCo produces a measured-code report in `target/site/jacoco/index.html`.

**Important:** Record the genuine final test totals, failures, errors, and any JaCoCo percentages *only after executing the final M2 version*. The prior M1 measured coverage was 100% (instructions and branches) for the M1 code, but it is **not** claimed as an M2 coverage result. Do not fabricate execution output or claim that the final M2 source was already independently reviewed.

## 9. Team Contribution Matrix

| Contributor | Main responsibility in M2 | M2 evidence | Confirmation |
|---|---|---|---|
| Moath Abd Salam Bani Fadel, 2334657 (`Moath-c`) | Implement extension of `BookingRequest`, customer-type enum, `DiscountCalculator`, booking price integration, focused payment assertion and regression-test expectation updates | Branch `feature/m2-moath`; replace this entry with actual M2 commits after they are pushed | Team must verify |
| Mohammad Omar Abu Khorj, 2332768 (`mohammadAK09`) | Six-row pair-wise model, disjoint and complete ISP blocks, constraints, `DiscountCalculatorTest` parameterized and negative tests, documentation and cumulative report | Branch `feature/m2-mohammad`; replace this entry with actual M2 commits after they are pushed | Team must verify |

Both members previously contributed genuine M1 implementation, testing and reporting commits (see the retained `docs/M1_REPORT_DRAFT.md` and Git history). This matrix must be checked against **actual M2 commits**, not the preparatory assignment of tasks alone.

## Appendix A. AI Use Declaration and Log

**Declaration:** Generative AI materially influenced the code, tests, modeling and drafting of this project. The team must independently inspect the test design and outputs before declaring that the final artifact was reviewed.

| Date | Tool | Assistance | Files / evidence | Verification status |
|---|---|---|---|---|
| Nov 4, 2026 | ChatGPT | Guidance for two M1 Red-Green-Refactor cycles, code and validation tests | M1 production/tests and documented commit sequence | M1 test outcomes recorded; see M1 report |
| Nov 11, 2026 | ChatGPT | Suggestions for sold-out, payment-failure and null-request unit tests and M1 report writing | M1 tests and report | M1 outcomes recorded; see M1 report |
| Nov 20, 2026 | ChatGPT | Strengthened success assertions, documentation and troubleshooting | M1 tests, README, report | 18 M1 tests passed locally; M1 JaCoCo checked |
| Dec 17, 2026 | ChatGPT | Suggested M2 discount implementation, six-row feasible pair-wise model, parameterized and focused tests, integration test, report text and setup scripts | M2 code/tests/model/report | **Team test execution and independent verification required before submission** |

## Finalization checklist

- [ ] Run the final full Maven suite; enter real test results and final coverage if quoted.
- [ ] Verify the 15 feasible pairs and expected percentages against the instructor's PDF.
- [ ] Confirm each member's actual commit hashes and matrix responsibilities.
- [ ] Update final SHA after merging an M2 PR into `main`.
- [ ] Review and approve AI-assisted work, record disclosure accurately, and prepare `report.pdf`.
- [ ] Create and verify `repository.bundle`, `submission-manifest.txt`, and the Moodle ZIP; provide the GitHub URL.

**Report status: DRAFT - not a completed or verified M2 submission.**
