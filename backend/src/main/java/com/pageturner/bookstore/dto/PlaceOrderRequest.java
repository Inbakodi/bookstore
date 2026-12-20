package com.pageturner.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Checkout request. Deliberately has NO card number, expiry or CVV fields: unknown JSON fields are
 * rejected (400), so card data can never be accepted by this endpoint. The card is tokenised by the
 * payment provider in the browser; this API receives only the masked summary (method, brand, last4).
 * Totals are NOT accepted from the client - the server recomputes them.
 */
@Schema(description = "Place an order. Totals are calculated by the server; card details are never sent here.")
public record PlaceOrderRequest(
        @NotEmpty(message = "The basket is empty.") @Size(max = 50) List<@Valid Line> items,
        @NotNull(message = "Select a delivery address.") Long addressId,
        @Schema(description = "Gift points to redeem (0 = none). 100 points = $1.00") @Min(0) Integer pointsToRedeem,
        @Valid @NotNull(message = "Payment details are required.") PaymentInfo payment) {

    public record Line(
            @NotNull Long bookId,
            @Min(value = 1, message = "Quantity must be at least 1.") @Max(value = 20, message = "Quantity cannot exceed 20.") int quantity) {
    }

    @Schema(description = "Masked payment summary from the payment provider. NEVER the card number, expiry or CVV.")
    public record PaymentInfo(
            @Schema(allowableValues = {"credit", "debit"}, description = "Omit / ignored when gift points cover the whole order")
            @Pattern(regexp = "credit|debit", message = "Payment method must be 'credit' or 'debit'.") String method,
            @Size(max = 30) String brand,
            @Schema(description = "Last 4 digits only", example = "4242")
            @Pattern(regexp = "^[0-9]{4}$", message = "last4 must be exactly 4 digits.") String last4,
            @Schema(description = "Provider authorisation reference (opaque token, not card data)") @Size(max = 100) String authorizationRef) {
    }
}
