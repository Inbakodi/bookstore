package com.pageturner.bookstore.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.pageturner.bookstore.entity.OrderStatus;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class CancellationPolicyTest {

    private static final Instant PLACED = Instant.parse("2026-12-20T10:00:00Z");

    @Test
    void processingOrderWithinWindowIsEligible() {
        var e = CancellationPolicy.check(OrderStatus.PROCESSING, PLACED, PLACED.plus(Duration.ofHours(6)));
        assertThat(e.eligible()).isTrue();
        assertThat(e.reason()).isEmpty();
    }

    @Test
    void exactlyAtFortyEightHoursIsStillEligible() {
        assertThat(CancellationPolicy.check(OrderStatus.PROCESSING, PLACED, PLACED.plus(Duration.ofHours(48))).eligible())
                .isTrue();
    }

    @Test
    void oneSecondAfterFortyEightHoursIsNotEligible() {
        var e = CancellationPolicy.check(OrderStatus.PROCESSING, PLACED, PLACED.plus(Duration.ofHours(48)).plusSeconds(1));
        assertThat(e.eligible()).isFalse();
        assertThat(e.reason()).contains("48-hour");
    }

    @Test
    void shippedAndDeliveredOrdersCannotBeCancelledEvenInsideTheWindow() {
        Instant now = PLACED.plus(Duration.ofHours(1));
        assertThat(CancellationPolicy.check(OrderStatus.SHIPPED, PLACED, now).eligible()).isFalse();
        assertThat(CancellationPolicy.check(OrderStatus.DELIVERED, PLACED, now).eligible()).isFalse();
        assertThat(CancellationPolicy.check(OrderStatus.SHIPPED, PLACED, now).reason()).contains("shipped");
    }

    @Test
    void alreadyCancelledOrderCannotBeCancelledAgain() {
        var e = CancellationPolicy.check(OrderStatus.CANCELLED, PLACED, PLACED.plus(Duration.ofHours(1)));
        assertThat(e.eligible()).isFalse();
        assertThat(e.reason()).contains("already been cancelled");
    }

    @Test
    void deadlineIsFortyEightHoursAfterPlacement() {
        assertThat(CancellationPolicy.deadline(PLACED)).isEqualTo(PLACED.plus(Duration.ofHours(48)));
    }
}
