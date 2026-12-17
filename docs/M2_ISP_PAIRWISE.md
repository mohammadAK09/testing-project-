# Milestone 2 - Input Space Partitioning and Pair-Wise Model

## Source and scope

Based on the instructor's `Software_Testing_Project.pdf`, Section 7, particularly Sections 7.2 and 7.3. This model tests `DiscountCalculator` inputs; it does not attempt exhaustive test combinations.

## ISP characteristics and disjoint/complete blocks

| Characteristic | Block | Sample | Valid? |
|---|---|---|---|
| `customerType` | `NEW` | `NEW` | Yes |
| | `REGULAR` | `REGULAR` | Yes |
| | `PREMIUM` | `PREMIUM` | Yes |
| | `null` | `null` | No; focused negative test |
| `totalOrdersInLastYear` | Negative (`< 0`) | `-1` | No; focused negative test |
| | Low (`0..9`) | `0`, `9` | Yes |
| | Loyal (`>= 10`) | `10` | Yes, except `NEW` |
| `subscribedToNewsletter` | Not subscribed | `false` | Yes |
| | Subscribed | `true` | Yes |

The blocks are **disjoint** within each characteristic: an input cannot belong to two blocks. They are **complete** for the Java input domains: all three enum values plus null, all integer counts, and both boolean values. Only valid blocks participate in the feasible pair-wise suite; invalid blocks have dedicated tests.

## Constraint / excluded rows

`customerType=NEW` together with `totalOrdersInLastYear >= 10` is **infeasible** and must throw `IllegalArgumentException` regardless of newsletter subscription. Therefore these two combinations are excluded from the valid suite:

- `NEW`, `>=10`, `false`
- `NEW`, `>=10`, `true`

Null types and negative orders are invalid, not normal valid pair-wise rows. They are tested separately.

## Final minimal feasible pair-wise test set

| ID | Customer type | Orders | Order block | Newsletter | Expected discount | Reason |
|---|---|---:|---|---|---:|---|
| P01 | NEW | 0 | 0..9 | false | 5% | Base, no bonus |
| P02 | NEW | 9 | 0..9 | true | 7% | Base + newsletter |
| P03 | REGULAR | 9 | 0..9 | true | 10% | Base + type + newsletter |
| P04 | REGULAR | 10 | >=10 | false | 13% | Base + type + loyalty |
| P05 | PREMIUM | 0 | 0..9 | false | 10% | Base + type |
| P06 | PREMIUM | 10 | >=10 | true | **15%** | 5 + 5 + 5 + 2 = 17%; capped at 15% |

### Why these six rows are sufficient and irredundant

There are **15 feasible distinct pairs** across the three input characteristics:

- Customer type x order block: 5 pairs (NEW/low, REGULAR/low, REGULAR/loyal, PREMIUM/low, PREMIUM/loyal).
- Customer type x newsletter: 6 pairs (each of the three types with true and false).
- Order block x newsletter: 4 pairs (both valid order blocks with true and false).

The six rows cover all 15 feasible pairs. **Six is also a lower bound** because the customer-type x newsletter dimension alone has six distinct pairs and each row can cover only one of them. Therefore removing any row would lose at least one required customer-type/newsletter pair. This avoids an exhaustive valid suite of ten combinations and the unfiltered 12-combination Cartesian product.

## Automated test mapping

- `DiscountCalculatorTest.coversAllFeasiblePairs`: six parameterized invocations P01-P06.
- Focused negative tests: null type, negative orders, and infeasible NEW/loyal.
- Focused cap test: PREMIUM/loyal/newsletter returns exactly 15%.
- `BookingManagerDiscountIntegrationTest`: 505 cents, NEW, newsletter=true => 7%; discount `505 * 7 / 100 = 35` cents using integer division; final payment of **470** cents.

## Limitation of pair-wise testing

Pair-wise coverage exercises every **feasible two-factor interaction** but does not guarantee detection of defects triggered only by three-factor interactions, all numerical values within a block, or differences between mocked and real external services. That is why focused invalid, boundary, cap and booking integration assertions supplement the model. A pair-wise table also does not replace verification of the expected results.

## Team validation

This is an AI-assisted draft. Before submitting, students must confirm the 15 pairs, expected percentages, constraints, and that the test suite passed on their actual checked-in version.
