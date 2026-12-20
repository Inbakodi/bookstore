package com.pageturner.bookstore.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pure pricing rules (no I/O) - the server's source of truth for order totals.
 * Mirrors the frontend constants: flat shipping 4.99, free from 35.00, 1 gift point = 0.01,
 * and 1 point earned per whole dollar paid.
 */
public final class PricingRules {

    public static final BigDecimal SHIPPING_FLAT = new BigDecimal("4.99");
    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("35.00");
    public static final BigDecimal POINT_VALUE = new BigDecimal("0.01");

    private PricingRules() {
    }

    public record Totals(BigDecimal subtotal, BigDecimal shipping, BigDecimal pointsDiscount, BigDecimal total) {
    }

    public static BigDecimal shipping(BigDecimal subtotal) {
        boolean free = subtotal.signum() == 0 || subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0;
        return free ? money(BigDecimal.ZERO) : SHIPPING_FLAT;
    }

    /** Largest number of points that can be applied: never above the balance or the order value. */
    public static int maxRedeemablePoints(int balance, BigDecimal payableBeforePoints) {
        int byValue = payableBeforePoints.divide(POINT_VALUE, 0, RoundingMode.FLOOR).intValueExact();
        return Math.max(0, Math.min(balance, byValue));
    }

    public static Totals totals(BigDecimal subtotal, int pointsToRedeem) {
        BigDecimal sub = money(subtotal);
        BigDecimal ship = shipping(sub);
        BigDecimal beforePoints = sub.add(ship);
        BigDecimal discount = money(POINT_VALUE.multiply(BigDecimal.valueOf(pointsToRedeem))).min(beforePoints);
        return new Totals(sub, ship, discount, money(beforePoints.subtract(discount)));
    }

    /** Points earned on an order: one per whole dollar actually paid by card. */
    public static int pointsEarned(BigDecimal total) {
        return total.setScale(0, RoundingMode.FLOOR).intValueExact();
    }

    private static BigDecimal money(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }
}
