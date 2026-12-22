package com.danipl.bugbounty.easy.invoicecalculator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Calculates invoice totals with optional coupon discounts and tax, and keeps
 * an in-memory audit log of generated summaries.
 *
 * <p>Contract:
 * <ul>
 *   <li>All monetary outputs ({@code subtotal}, {@code discount}, {@code tax}, {@code total})
 *       are rounded to 2 decimal places using {@link RoundingMode#HALF_UP}.</li>
 *   <li>{@code subtotal} is the exact sum of {@code unitPrice * quantity} across all items,
 *       rounded to 2 decimal places.</li>
 *   <li>A coupon applies when {@code now <= expiresAt} and {@code subtotal >= minSubtotal}.
 *       Discounts are capped at {@code subtotal}.</li>
 *   <li>{@code tax} is computed on {@code subtotal - discount} multiplied by {@code taxRate}.</li>
 *   <li>Recorded invoice history cannot be altered by callers through the returned list.</li>
 * </ul>
 */
public final class InvoiceCalculator {

    private static final int MONEY_SCALE = 2;
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    private final Clock clock;
    private final BigDecimal taxRate;
    private final List<InvoiceSummary> history = new ArrayList<>();

    public InvoiceCalculator(Clock clock, BigDecimal taxRate) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
        Objects.requireNonNull(taxRate, "taxRate must not be null");
        if (taxRate.signum() < 0) {
            throw new IllegalArgumentException("taxRate must be non-negative");
        }
        this.taxRate = taxRate;
    }

    /**
     * Calculates an invoice summary for the given line items and optional coupon,
     * appends it to the calculator's history, and returns it.
     */
    public InvoiceSummary calculate(String invoiceId, List<LineItem> items, Coupon coupon) {
        if (invoiceId == null || invoiceId.isBlank()) {
            throw new IllegalArgumentException("invoiceId must not be blank");
        }
        Objects.requireNonNull(items, "items must not be null");
        if (items.isEmpty()) {
            throw new IllegalArgumentException("items must not be empty");
        }

        BigDecimal rawSubtotal = BigDecimal.ZERO;
        for (LineItem item : items) {
            Objects.requireNonNull(item, "line item must not be null");
            rawSubtotal = rawSubtotal.add(item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }
        BigDecimal subtotal = roundToCents(rawSubtotal);

        BigDecimal rawDiscount = computeDiscount(subtotal, coupon, clock.instant());
        BigDecimal discount = roundToCents(rawDiscount.min(subtotal));

        BigDecimal taxableAmount = subtotal.subtract(discount);
        BigDecimal tax = roundToCents(taxableAmount.multiply(taxRate));
        BigDecimal total = roundToCents(taxableAmount.add(tax));

        InvoiceSummary summary = new InvoiceSummary(
                invoiceId,
                List.copyOf(items),
                subtotal,
                discount,
                tax,
                total,
                clock.instant()
        );
        history.add(summary);
        return summary;
    }

    /**
     * Returns all previously calculated invoice summaries in chronological order.
     */
    public List<InvoiceSummary> history() {
        return List.copyOf(history);
    }

    private BigDecimal computeDiscount(BigDecimal subtotal, Coupon coupon, Instant now) {
        if (coupon == null || !isCouponEligible(subtotal, coupon, now)) {
            return BigDecimal.ZERO;
        }
        return switch (coupon.type()) {
            case FIXED_AMOUNT -> coupon.value();
            case PERCENTAGE -> subtotal.multiply(coupon.value().divide(ONE_HUNDRED));
        };
    }

    private boolean isCouponEligible(BigDecimal subtotal, Coupon coupon, Instant now) {
        if (now.isAfter(coupon.expiresAt())) {
            return false;
        }
        return subtotal.compareTo(coupon.minSubtotal()) >= 0;
    }

    private static BigDecimal roundToCents(BigDecimal value) {
        return value.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public enum DiscountType {
        FIXED_AMOUNT,
        PERCENTAGE
    }

    public record LineItem(String sku, int quantity, BigDecimal unitPrice) {
        public LineItem {
            if (sku == null || sku.isBlank()) {
                throw new IllegalArgumentException("sku must not be blank");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("quantity must be positive");
            }
            Objects.requireNonNull(unitPrice, "unitPrice must not be null");
            if (unitPrice.signum() < 0) {
                throw new IllegalArgumentException("unitPrice must be non-negative");
            }
        }
    }

    public record Coupon(
            String code,
            DiscountType type,
            BigDecimal value,
            BigDecimal minSubtotal,
            Instant expiresAt
    ) {
        public Coupon {
            if (code == null || code.isBlank()) {
                throw new IllegalArgumentException("code must not be blank");
            }
            Objects.requireNonNull(type, "type must not be null");
            Objects.requireNonNull(value, "value must not be null");
            Objects.requireNonNull(minSubtotal, "minSubtotal must not be null");
            Objects.requireNonNull(expiresAt, "expiresAt must not be null");
            if (value.signum() < 0) {
                throw new IllegalArgumentException("value must be non-negative");
            }
            if (minSubtotal.signum() < 0) {
                throw new IllegalArgumentException("minSubtotal must be non-negative");
            }
        }
    }

    public record InvoiceSummary(
            String invoiceId,
            List<LineItem> items,
            BigDecimal subtotal,
            BigDecimal discount,
            BigDecimal tax,
            BigDecimal total,
            Instant calculatedAt
    ) {
        public InvoiceSummary {
            items = List.copyOf(items);
        }
    }
}
