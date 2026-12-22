# Bug Bounty: Invoice Calculator

**Difficulty**: `easy` | **Scenario**: `PR Review` | **Time Box**: `~15-20 min`

## 1. Context

The billing service uses `InvoiceCalculator` to turn cart line items and an optional promotional coupon into a finalized `InvoiceSummary` with subtotal, discount, tax, and total. Each calculated summary is also kept in an in-memory audit list read by downstream reporting endpoints.

## 2. Ticket / PR Summary

**PR #418 — Extract `InvoiceCalculator` for checkout invoicing**

> Moves invoice pricing math, coupon eligibility checks, and per-instance invoice history out of the controller into a dedicated helper class.
>
> - Accepts `Clock` and `taxRate` via constructor for deterministic billing tests.
> - Supports `FIXED_AMOUNT` and `PERCENTAGE` coupons with minimum subtotal and expiration rules.
> - Stores calculated summaries so callers can inspect `history()`.
>
> Please review before merge. Finance expects exact cent-level rounding, strict coupon policy adherence, and an audit log that callers cannot tamper with.

## 3. Expected Invariants & Contract

- All monetary outputs (`subtotal`, `discount`, `tax`, `total`) are rounded to **2 decimal places** using **`RoundingMode.HALF_UP`**.
- `subtotal` is the exact sum of `unitPrice * quantity` across all line items, rounded to 2 decimal places.
- A coupon applies when **both** conditions hold:
  - Current time (`clock.instant()`) is **on or before** `expiresAt` (`now <= expiresAt`).
  - `subtotal` is **at least** `minSubtotal` (`subtotal >= minSubtotal`).
- Discounts are capped at `subtotal` (taxable amount is never negative).
- `tax` is computed as `(subtotal - discount) * taxRate`, rounded to 2 decimal places.
- `total` equals `(subtotal - discount) + tax`.
- The audit list returned by `history()` contains calculated summaries in chronological order and cannot be modified by callers to alter the calculator's internal state.
- Public method signatures and nested record signatures remain unchanged.

## 4. Your Mission

1. **Triage** — Review `InvoiceCalculator.java` and list every defect you suspect with:
   - Severity (`CRITICAL` / `HIGH` / `MEDIUM` / `LOW`)
   - Location (method / lines)
   - Root cause (why it violates an invariant)
   - Proposed fix (minimal change, no unnecessary rewrites)
2. **Patch** — Fix the defects in `InvoiceCalculator.java` (do **not** alter test expectations).
3. **Verify** — Confirm all regression and invariant tests pass.

## 5. How to Run Tests

```bash
./gradlew test --tests "com.danipl.bugbounty.easy.invoicecalculator.*"
```

## 6. What Interviewers Evaluate

- **Bug recall & precision** — Real defects caught vs. missed or false positives
- **Severity prioritization** — Distinguishing billing-impacting defects from minor nits
- **Root-cause thinking** — Fixing the underlying invariant, not patching symptoms
- **Blast radius** — Minimal, readable edits that keep all regression tests green
- **Communication** — Clear explanation of failure scenarios and trade-offs

## 7. Self-Review Checklist

- [ ] Checked boundary values (exact thresholds, timestamps, zero, negative, null, empty)
- [ ] Checked numerical precision and rounding behavior
- [ ] Checked internal state encapsulation and returned collections
- [ ] Checked input validation and discount capping
- [ ] All tests pass without modifying test assertions

---

*Want an answer key and graded review? Share your findings and patch with `/bug-bounty-coach`.*
