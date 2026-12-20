package com.pageturner.bookstore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number")
    private String orderNumber;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "placed_at")
    private Instant placedAt;

    @Convert(converter = OrderStatus.JpaConverter.class)
    private OrderStatus status;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    private BigDecimal subtotal;

    private BigDecimal shipping;

    @Column(name = "points_used")
    private int pointsUsed;

    @Column(name = "points_discount")
    private BigDecimal pointsDiscount;

    private BigDecimal total;

    @Embedded
    private ShippingAddress address;

    @Embedded
    private PaymentSummary payment;

    @OneToMany(mappedBy = "order", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
        // for JPA
    }

    public Order(String orderNumber, Long userId, Instant placedAt, BigDecimal subtotal, BigDecimal shipping,
                 int pointsUsed, BigDecimal pointsDiscount, BigDecimal total, ShippingAddress address,
                 PaymentSummary payment) {
        this.orderNumber = orderNumber;
        this.userId = userId;
        this.placedAt = placedAt;
        this.status = OrderStatus.PROCESSING;
        this.subtotal = subtotal;
        this.shipping = shipping;
        this.pointsUsed = pointsUsed;
        this.pointsDiscount = pointsDiscount;
        this.total = total;
        this.address = address;
        this.payment = payment;
    }

    public void addItem(OrderItem item) {
        item.setOrder(this);
        items.add(item);
    }

    public void cancel(Instant when) {
        this.status = OrderStatus.CANCELLED;
        this.cancelledAt = when;
    }

    public Long getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public Long getUserId() {
        return userId;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getShipping() {
        return shipping;
    }

    public int getPointsUsed() {
        return pointsUsed;
    }

    public BigDecimal getPointsDiscount() {
        return pointsDiscount;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public ShippingAddress getAddress() {
        return address;
    }

    public PaymentSummary getPayment() {
        return payment;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
