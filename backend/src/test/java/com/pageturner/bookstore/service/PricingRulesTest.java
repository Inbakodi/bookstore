package com.pageturner.bookstore.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PricingRulesTest {

    private static BigDecimal bd(String v) {
        return new BigDecimal(v);
    }

    @Test
    void shippingIsFlatBelowThresholdAndFreeFromThirtyFive() {
        assertThat(PricingRules.shipping(bd("34.99"))).isEqualByComparingTo("4.99");
        assertThat(PricingRules.shipping(bd("35.00"))).isEqualByComparingTo("0.00");
        assertThat(PricingRules.shipping(bd("120.00"))).isEqualByComparingTo("0.00");
        assertThat(PricingRules.shipping(bd("0"))).isEqualByComparingTo("0.00");
    }

    @Test
    void totalsWithoutPoints() {
        var t = PricingRules.totals(bd("15.99"), 0);
        assertThat(t.subtotal()).isEqualByComparingTo("15.99");
        assertThat(t.shipping()).isEqualByComparingTo("4.99");
        assertThat(t.pointsDiscount()).isEqualByComparingTo("0.00");
        assertThat(t.total()).isEqualByComparingTo("20.98"); // matches seed order BK-100198
    }

    @Test
    void oneHundredPointsAreWorthOneDollar() {
        var t = PricingRules.totals(bd("54.98"), 500);
        assertThat(t.pointsDiscount()).isEqualByComparingTo("5.00");
        assertThat(t.total()).isEqualByComparingTo("49.98"); // matches seed order BK-100077
    }

    @Test
    void discountNeverExceedsOrderValue() {
        var t = PricingRules.totals(bd("10.00"), 100_000); // 1000.00 of points on a 14.99 order
        assertThat(t.pointsDiscount()).isEqualByComparingTo("14.99");
        assertThat(t.total()).isEqualByComparingTo("0.00");
    }

    @Test
    void maxRedeemableIsLimitedByBalanceAndByOrderValue() {
        assertThat(PricingRules.maxRedeemablePoints(1250, bd("20.98"))).isEqualTo(1250);   // balance (1250) < order value (2098 pts)
        assertThat(PricingRules.maxRedeemablePoints(5000, bd("20.98"))).isEqualTo(2098);   // order value is the limit
        assertThat(PricingRules.maxRedeemablePoints(0, bd("20.98"))).isZero();
        assertThat(PricingRules.maxRedeemablePoints(50, bd("0.00"))).isZero();
    }

    @Test
    void pointsEarnedIsOnePerWholeDollarPaid() {
        assertThat(PricingRules.pointsEarned(bd("20.98"))).isEqualTo(20);
        assertThat(PricingRules.pointsEarned(bd("0.99"))).isZero();
        assertThat(PricingRules.pointsEarned(bd("0.00"))).isZero();
    }
}
