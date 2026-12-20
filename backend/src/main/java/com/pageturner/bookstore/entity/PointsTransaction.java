package com.pageturner.bookstore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** One line of the gift-points ledger: points &gt; 0 earned, &lt; 0 redeemed. */
@Entity
@Table(name = "points_transactions")
public class PointsTransaction {

    public enum Reason { OPENING_BALANCE, WELCOME_BONUS, REDEEMED, EARNED, REFUND, EARNED_REVERSAL }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "order_id")
    private Long orderId;

    private int points;

    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private Reason reason;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    protected PointsTransaction() {
        // for JPA
    }

    public PointsTransaction(Long userId, Long orderId, int points, Reason reason) {
        this.userId = userId;
        this.orderId = orderId;
        this.points = points;
        this.reason = reason;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public int getPoints() {
        return points;
    }

    public Reason getReason() {
        return reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
