package com.pageturner.bookstore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Masked payment summary - the ONLY payment information this system stores.
 * Never the card number, expiry or CVV (the database also enforces last4 = 0 or 4 digits).
 */
@Embeddable
public class PaymentSummary {

    @Column(name = "payment_method")
    private String method;

    @Column(name = "payment_brand")
    private String brand;

    @Column(name = "payment_last4")
    private String last4;

    protected PaymentSummary() {
        // for JPA
    }

    public PaymentSummary(String method, String brand, String last4) {
        this.method = method;
        this.brand = brand;
        this.last4 = last4;
    }

    public String getMethod() {
        return method;
    }

    public String getBrand() {
        return brand;
    }

    public String getLast4() {
        return last4;
    }
}
