package com.pageturner.bookstore.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Order as consumed by the UI (mirrors the mock shape: id, placedAt, status, items, totals, address, payment). */
public record OrderDto(
        String id,
        Instant placedAt,
        String status,
        List<Item> items,
        BigDecimal subtotal,
        BigDecimal shipping,
        int pointsUsed,
        BigDecimal pointsDiscount,
        BigDecimal total,
        int pointsEarned,
        AddressDto address,
        Payment payment,
        Cancellation cancellation) {

    public record Item(Long bookId, String title, BigDecimal price, int quantity) {
    }

    public record Payment(String method, String brand, String last4) {
    }

    /** Whether the customer can still cancel, so the UI doesn't have to re-implement the rule. */
    public record Cancellation(boolean eligible, String reason, Instant deadline, Instant cancelledAt) {
    }
}
