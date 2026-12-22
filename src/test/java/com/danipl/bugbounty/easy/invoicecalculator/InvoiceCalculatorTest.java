package com.danipl.bugbounty.easy.invoicecalculator;

import com.danipl.bugbounty.easy.invoicecalculator.InvoiceCalculator.Coupon;
import com.danipl.bugbounty.easy.invoicecalculator.InvoiceCalculator.DiscountType;
import com.danipl.bugbounty.easy.invoicecalculator.InvoiceCalculator.InvoiceSummary;
import com.danipl.bugbounty.easy.invoicecalculator.InvoiceCalculator.LineItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InvoiceCalculator")
class InvoiceCalculatorTest {

    private static final Instant NOW = Instant.parse("2026-12-22T12:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Nested
    @DisplayName("Existing Behavior (Regression)")
    class ExistingBehavior {

        @Test
        @DisplayName("calculates subtotal, tax, and total without a coupon")
        void calculatesWithoutCoupon() {
            InvoiceCalculator calculator = new InvoiceCalculator(FIXED_CLOCK, new BigDecimal("0.10"));
            List<LineItem> items = List.of(
                    new LineItem("SKU-1", 2, new BigDecimal("25.00")),
                    new LineItem("SKU-2", 1, new BigDecimal("50.00"))
            );

            InvoiceSummary summary = calculator.calculate("INV-100", items, null);

            assertEquals(new BigDecimal("100.00"), summary.subtotal());
            assertEquals(new BigDecimal("0.00"), summary.discount());
            assertEquals(new BigDecimal("10.00"), summary.tax());
            assertEquals(new BigDecimal("110.00"), summary.total());
            assertEquals(NOW, summary.calculatedAt());
        }

        @Test
        @DisplayName("applies percentage coupon above minimum spend and caps fixed coupon at subtotal")
        void appliesPercentageAndCapsFixedCoupon() {
            InvoiceCalculator calculator = new InvoiceCalculator(FIXED_CLOCK, new BigDecimal("0.20"));
            Coupon percentCoupon = new Coupon(
                    "SAVE15",
                    DiscountType.PERCENTAGE,
                    new BigDecimal("15"),
                    new BigDecimal("50.00"),
                    NOW.plusSeconds(3600)
            );
            Coupon oversizedFixed = new Coupon(
                    "FREEBIE",
                    DiscountType.FIXED_AMOUNT,
                    new BigDecimal("500.00"),
                    new BigDecimal("10.00"),
                    NOW.plusSeconds(3600)
            );

            InvoiceSummary percentSummary = calculator.calculate(
                    "INV-101",
                    List.of(new LineItem("SKU-A", 1, new BigDecimal("100.00"))),
                    percentCoupon
            );
            assertEquals(new BigDecimal("15.00"), percentSummary.discount());
            assertEquals(new BigDecimal("17.00"), percentSummary.tax());
            assertEquals(new BigDecimal("102.00"), percentSummary.total());

            InvoiceSummary cappedSummary = calculator.calculate(
                    "INV-102",
                    List.of(new LineItem("SKU-B", 1, new BigDecimal("20.00"))),
                    oversizedFixed
            );
            assertEquals(new BigDecimal("20.00"), cappedSummary.discount());
            assertEquals(new BigDecimal("0.00"), cappedSummary.tax());
            assertEquals(new BigDecimal("0.00"), cappedSummary.total());
        }

        @Test
        @DisplayName("ignores expired coupon and accepts coupon expiring at current instant")
        void respectsExpirationBoundary() {
            InvoiceCalculator calculator = new InvoiceCalculator(FIXED_CLOCK, BigDecimal.ZERO);
            List<LineItem> items = List.of(new LineItem("SKU-1", 1, new BigDecimal("80.00")));
            Coupon expired = new Coupon(
                    "OLD10",
                    DiscountType.FIXED_AMOUNT,
                    new BigDecimal("10.00"),
                    new BigDecimal("20.00"),
                    NOW.minusSeconds(1)
            );
            Coupon expiringNow = new Coupon(
                    "LASTCHANCE",
                    DiscountType.FIXED_AMOUNT,
                    new BigDecimal("10.00"),
                    new BigDecimal("20.00"),
                    NOW
            );

            assertEquals(new BigDecimal("0.00"),
                    calculator.calculate("INV-103", items, expired).discount());
            assertEquals(new BigDecimal("10.00"),
                    calculator.calculate("INV-104", items, expiringNow).discount());
        }

        @Test
        @DisplayName("rejects invalid arguments")
        void rejectsInvalidArguments() {
            assertThrows(IllegalArgumentException.class,
                    () -> new InvoiceCalculator(FIXED_CLOCK, new BigDecimal("-0.01")));

            InvoiceCalculator calculator = new InvoiceCalculator(FIXED_CLOCK, BigDecimal.ZERO);
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.calculate(" ", List.of(new LineItem("SKU-1", 1, BigDecimal.ONE)), null));
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.calculate("INV-105", List.of(), null));
            assertThrows(IllegalArgumentException.class,
                    () -> new LineItem("SKU-1", 0, BigDecimal.ONE));
            assertThrows(IllegalArgumentException.class,
                    () -> new LineItem("SKU-1", 1, new BigDecimal("-1.00")));
        }

        @Test
        @DisplayName("records invoice summaries in chronological order")
        void recordsHistoryInOrder() {
            InvoiceCalculator calculator = new InvoiceCalculator(FIXED_CLOCK, BigDecimal.ZERO);
            List<LineItem> item = List.of(new LineItem("SKU-1", 1, new BigDecimal("10.00")));

            calculator.calculate("INV-1", item, null);
            calculator.calculate("INV-2", item, null);

            List<String> ids = calculator.history().stream()
                    .map(InvoiceSummary::invoiceId)
                    .toList();
            assertEquals(List.of("INV-1", "INV-2"), ids);
        }
    }

    @Nested
    @DisplayName("Monetary Precision")
    class MonetaryPrecision {

        @Test
        @DisplayName("rounds half-cent subtotals up to the nearest cent")
        void roundsHalfCentSubtotalsUp() {
            InvoiceCalculator calculator = new InvoiceCalculator(FIXED_CLOCK, BigDecimal.ZERO);

            InvoiceSummary s1 = calculator.calculate(
                    "INV-200",
                    List.of(new LineItem("SKU-P1", 1, new BigDecimal("1.005"))),
                    null
            );
            InvoiceSummary s2 = calculator.calculate(
                    "INV-201",
                    List.of(new LineItem("SKU-P2", 1, new BigDecimal("2.675"))),
                    null
            );

            assertEquals(new BigDecimal("1.01"), s1.subtotal());
            assertEquals(new BigDecimal("1.01"), s1.total());
            assertEquals(new BigDecimal("2.68"), s2.subtotal());
            assertEquals(new BigDecimal("2.68"), s2.total());
        }

        @Test
        @DisplayName("rounds half-cent tax amounts up accurately")
        void roundsHalfCentTaxUp() {
            InvoiceCalculator calculator = new InvoiceCalculator(FIXED_CLOCK, new BigDecimal("0.05"));

            InvoiceSummary summary = calculator.calculate(
                    "INV-202",
                    List.of(new LineItem("SKU-T1", 1, new BigDecimal("2.90"))),
                    null
            );

            assertEquals(new BigDecimal("0.15"), summary.tax());
            assertEquals(new BigDecimal("3.05"), summary.total());
        }
    }

    @Nested
    @DisplayName("Coupon Eligibility")
    class CouponEligibility {

        @Test
        @DisplayName("applies coupon when subtotal equals minimum spend threshold")
        void appliesCouponAtExactMinimumSpend() {
            InvoiceCalculator calculator = new InvoiceCalculator(FIXED_CLOCK, BigDecimal.ZERO);
            Coupon coupon = new Coupon(
                    "EXACT50",
                    DiscountType.FIXED_AMOUNT,
                    new BigDecimal("10.00"),
                    new BigDecimal("50.00"),
                    NOW.plusSeconds(60)
            );

            InvoiceSummary summary = calculator.calculate(
                    "INV-300",
                    List.of(new LineItem("SKU-M1", 2, new BigDecimal("25.00"))),
                    coupon
            );

            assertEquals(new BigDecimal("10.00"), summary.discount());
            assertEquals(new BigDecimal("40.00"), summary.total());
        }
    }

    @Nested
    @DisplayName("Audit History Isolation")
    class AuditHistoryIsolation {

        @Test
        @DisplayName("prevents callers from altering recorded invoice history")
        void preventsExternalHistoryMutation() {
            InvoiceCalculator calculator = new InvoiceCalculator(FIXED_CLOCK, BigDecimal.ZERO);
            calculator.calculate(
                    "INV-400",
                    List.of(new LineItem("SKU-H1", 1, new BigDecimal("15.00"))),
                    null
            );

            List<InvoiceSummary> snapshot = calculator.history();
            assertThrows(UnsupportedOperationException.class, snapshot::clear);
            assertEquals(1, calculator.history().size());
            assertEquals("INV-400", calculator.history().getFirst().invoiceId());
        }
    }
}
