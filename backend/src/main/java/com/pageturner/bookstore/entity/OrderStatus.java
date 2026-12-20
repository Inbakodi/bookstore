package com.pageturner.bookstore.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Order lifecycle. The database stores the display label ("Processing", ...), as the frontend uses it. */
public enum OrderStatus {
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @Converter
    public static class JpaConverter implements AttributeConverter<OrderStatus, String> {

        @Override
        public String convertToDatabaseColumn(OrderStatus status) {
            return status == null ? null : status.label;
        }

        @Override
        public OrderStatus convertToEntityAttribute(String value) {
            if (value == null) {
                return null;
            }
            for (OrderStatus s : values()) {
                if (s.label.equals(value)) {
                    return s;
                }
            }
            throw new IllegalStateException("Unknown order status in database: " + value);
        }
    }
}
