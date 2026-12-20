package com.pageturner.bookstore.controller;

import com.pageturner.bookstore.dto.BookDto;
import com.pageturner.bookstore.dto.OrderDto;
import com.pageturner.bookstore.dto.PlaceOrderRequest;
import com.pageturner.bookstore.dto.RecommendationsDto;
import com.pageturner.bookstore.service.CatalogService;
import com.pageturner.bookstore.service.OrderService;
import com.pageturner.bookstore.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Orders", description = "Checkout, order history, cancellation, Buy Again and recommendations (signed-in customers only)")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orders;
    private final RecommendationService recommendations;
    private final CatalogService catalog;

    public OrderController(OrderService orders, RecommendationService recommendations, CatalogService catalog) {
        this.orders = orders;
        this.recommendations = recommendations;
        this.catalog = catalog;
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Place an order",
            description = "The server recomputes subtotal, shipping and the gift-points discount from its own prices, checks stock "
                    + "and the points balance, and records only the masked payment summary (method, brand, last4). "
                    + "Card number / expiry / CVV fields are rejected with 400. 422 for business-rule failures (stock, points, address).")
    public OrderDto place(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PlaceOrderRequest request) {
        return orders.placeOrder(userId(jwt), request);
    }

    @GetMapping("/orders")
    @Operation(summary = "My order history (newest first)")
    public List<OrderDto> list(@AuthenticationPrincipal Jwt jwt) {
        return orders.list(userId(jwt));
    }

    @GetMapping("/orders/{orderNumber}")
    @Operation(summary = "One of my orders", description = "404 if the order does not exist or is not yours. Includes cancellation eligibility.")
    public OrderDto get(@AuthenticationPrincipal Jwt jwt, @PathVariable String orderNumber) {
        return orders.get(userId(jwt), orderNumber);
    }

    @PostMapping("/orders/{orderNumber}/cancel")
    @Operation(summary = "Cancel an order",
            description = "Allowed only while the order is Processing and within 48 hours of being placed (otherwise 422). "
                    + "Restores stock, refunds redeemed gift points and reverses points the order earned.")
    public OrderDto cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable String orderNumber) {
        return orders.cancel(userId(jwt), orderNumber);
    }

    @GetMapping("/me/buy-again")
    @Operation(summary = "Books I have bought before (Buy Again)",
            description = "Distinct books from non-cancelled orders, most recently bought first.")
    public List<BookDto> buyAgain(@AuthenticationPrincipal Jwt jwt) {
        return catalog.getBooksByIds(orders.purchasedBookIds(userId(jwt)));
    }

    @GetMapping("/me/recommendations")
    @Operation(summary = "Recommendations based on my order history",
            description = "`personalised=false` with an empty list means there is no order history yet.")
    public RecommendationsDto recommendations(@AuthenticationPrincipal Jwt jwt,
                                              @RequestParam(defaultValue = "4") @Min(1) @Max(24) int limit) {
        return recommendations.recommendations(userId(jwt), limit);
    }
}
