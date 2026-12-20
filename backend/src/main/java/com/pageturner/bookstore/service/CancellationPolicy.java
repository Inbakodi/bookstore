package com.pageturner.bookstore.service;

import com.pageturner.bookstore.entity.OrderStatus;
import java.time.Duration;
import java.time.Instant;

/** The 48-hour cancellation rule: only a "Processing" order placed within the last 48 hours may be cancelled. */
public final class CancellationPolicy {

    public static final Duration WINDOW = Duration.ofHours(48);

    private CancellationPolicy() {
    }

    public record Eligibility(boolean eligible, String reason) {
    }

    public static Instant deadline(Instant placedAt) {
        return placedAt.plus(WINDOW);
    }

    public static Eligibility check(OrderStatus status, Instant placedAt, Instant now) {
        if (status == OrderStatus.CANCELLED) {
            return new Eligibility(false, "This order has already been cancelled.");
        }
        if (status != OrderStatus.PROCESSING) {
            return new Eligibility(false,
                    "Orders that are " + status.label().toLowerCase() + " cannot be cancelled.");
        }
        if (now.isAfter(deadline(placedAt))) {
            return new Eligibility(false, "The 48-hour cancellation window has passed.");
        }
        return new Eligibility(true, "");
    }
}
