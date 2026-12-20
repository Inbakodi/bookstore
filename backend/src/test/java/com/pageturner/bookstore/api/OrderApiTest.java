package com.pageturner.bookstore.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class OrderApiTest extends ApiTestSupport {

    // ---------- placing orders ----------

    @Test
    void serverComputesTotalsStockAndPoints() throws Exception {
        Session alex = loginAlex();
        long address = firstAddressId(alex);

        // book 1 = 16.99, book 21 = 9.99 -> subtotal 36.97 (free shipping), redeem 500 pts = $5.00
        JsonNode order = read(postJson("/api/orders", alex, orderJson(address, 500, lines(1, 1, 21, 2), VISA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("Processing"))
                .andExpect(jsonPath("$.subtotal").value(36.97))
                .andExpect(jsonPath("$.shipping").value(0.0))
                .andExpect(jsonPath("$.pointsDiscount").value(5.0))
                .andExpect(jsonPath("$.total").value(31.97))
                .andExpect(jsonPath("$.pointsEarned").value(31))
                .andExpect(jsonPath("$.payment.last4").value("4242"))
                .andExpect(jsonPath("$.cancellation.eligible").value(true)));
        assertThat(order.get("id").asText()).matches("BK-\\d+");

        assertThat(stock(1)).isEqualTo(24);
        assertThat(stock(21)).isEqualTo(23);
        assertThat(giftPoints(alex)).isEqualTo(1250 - 500 + 31);
    }

    @Test
    void shippingIsChargedBelowThirtyFiveDollars() throws Exception {
        Session alex = loginAlex();
        postJson("/api/orders", alex, orderJson(firstAddressId(alex), 0, lines(21, 1), VISA)) // 9.99
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shipping").value(4.99))
                .andExpect(jsonPath("$.total").value(14.98))
                .andExpect(jsonPath("$.pointsEarned").value(14));
    }

    @Test
    void clientCannotInfluencePricesOrTotals() throws Exception {
        Session alex = loginAlex();
        String body = "{\"items\":[{\"bookId\":1,\"quantity\":1,\"price\":0.01}],\"addressId\":%d,\"pointsToRedeem\":0,\"payment\":%s}"
                .formatted(firstAddressId(alex), VISA);
        postJson("/api/orders", alex, body).andExpect(status().isBadRequest());

        String withTotal = "{\"items\":%s,\"addressId\":%d,\"pointsToRedeem\":0,\"total\":0.01,\"payment\":%s}"
                .formatted(lines(1, 1), firstAddressId(alex), VISA);
        postJson("/api/orders", alex, withTotal).andExpect(status().isBadRequest());
        assertThat(orderCount()).isEqualTo(4);
    }

    @Test
    void cardNumberCvvAndExpiryAreRefusedAndNeverStored() throws Exception {
        Session alex = loginAlex();
        long address = firstAddressId(alex);
        for (String extra : new String[] {"\"cardNumber\":\"4242424242424242\"", "\"cvv\":\"123\"", "\"expiry\":\"12/30\""}) {
            String payment = "{\"method\":\"credit\",\"brand\":\"Visa\",\"last4\":\"4242\"," + extra + "}";
            postJson("/api/orders", alex, orderJson(address, 0, lines(1, 1), payment)).andExpect(status().isBadRequest());
        }
        assertThat(orderCount()).isEqualTo(4);
        assertThat(stock(1)).isEqualTo(25);
    }

    @Test
    void paymentFieldsAreValidated() throws Exception {
        Session alex = loginAlex();
        long address = firstAddressId(alex);
        String badLast4 = "{\"method\":\"credit\",\"brand\":\"Visa\",\"last4\":\"42a2\"}";
        String longLast4 = "{\"method\":\"credit\",\"brand\":\"Visa\",\"last4\":\"4242424242424242\"}";
        String badMethod = "{\"method\":\"cash\",\"brand\":\"Visa\",\"last4\":\"4242\"}";
        for (String payment : new String[] {badLast4, longLast4, badMethod}) {
            postJson("/api/orders", alex, orderJson(address, 0, lines(1, 1), payment)).andExpect(status().isBadRequest());
        }
        // missing payment entirely
        postJson("/api/orders", alex, "{\"items\":%s,\"addressId\":%d,\"pointsToRedeem\":0}".formatted(lines(1, 1), address))
                .andExpect(status().isBadRequest());
        // a card order with an empty payment summary is a business error, not a silent free order
        postJson("/api/orders", alex, orderJson(address, 0, lines(1, 1), "{}")).andExpect(status().isUnprocessableEntity());
        assertThat(orderCount()).isEqualTo(4);
    }

    @Test
    void requestShapeIsValidated() throws Exception {
        Session alex = loginAlex();
        long address = firstAddressId(alex);
        postJson("/api/orders", alex, orderJson(address, 0, "[]", VISA)).andExpect(status().isBadRequest());
        postJson("/api/orders", alex, orderJson(address, -5, lines(1, 1), VISA)).andExpect(status().isBadRequest());
        postJson("/api/orders", alex, orderJson(address, 0, lines(1, 0), VISA)).andExpect(status().isBadRequest());
        postJson("/api/orders", alex, orderJson(address, 0, lines(1, 21), VISA)).andExpect(status().isBadRequest());
        postJson("/api/orders", alex, "not json").andExpect(status().isBadRequest());
        assertThat(orderCount()).isEqualTo(4);
    }

    @Test
    void businessRuleViolationsReturn422AndChangeNothing() throws Exception {
        Session alex = loginAlex();
        long address = firstAddressId(alex);

        postJson("/api/orders", alex, orderJson(address, 0, lines(9999, 1), VISA)).andExpect(status().isUnprocessableEntity());
        postJson("/api/orders", alex, orderJson(999999, 0, lines(1, 1), VISA)).andExpect(status().isUnprocessableEntity());
        // same book on two lines is merged: 15 + 15 = 30 > 20 allowed per book
        postJson("/api/orders", alex, orderJson(address, 0, lines(1, 15, 1, 15), VISA))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("You can order at most 20 copies of a single book."));
        // more points than the balance (1250) ...
        postJson("/api/orders", alex, orderJson(address, 1251, lines(1, 5), VISA)).andExpect(status().isUnprocessableEntity());
        // ... or than the order is worth: book 21 + shipping = $14.98 = 1498 points, even with a bigger balance
        jdbc.update("update users set gift_points = 5000 where id = ?", alex.userId());
        postJson("/api/orders", alex, orderJson(address, 1499, lines(21, 1), VISA))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("You can redeem at most 1498 points on this order."));
        assertThat(giftPoints(alex)).isEqualTo(5000);
        assertThat(orderCount()).isEqualTo(4);

        jdbc.update("update books set stock = 2 where id = 1");
        postJson("/api/orders", alex, orderJson(address, 0, lines(1, 3), VISA))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Only 2 copies of \"The Lantern Keeper\" left in stock."));
        assertThat(stock(1)).isEqualTo(2);
    }

    @Test
    void cannotShipToSomeoneElsesAddress() throws Exception {
        Session alex = loginAlex();
        Session other = register("Other", "other@example.com", "password123");
        long othersAddress = addAddress(other);
        postJson("/api/orders", alex, orderJson(othersAddress, 0, lines(1, 1), VISA)).andExpect(status().isUnprocessableEntity());
        assertThat(orderCount()).isEqualTo(4);
    }

    @Test
    void pointsCanCoverTheWholeOrderAndThenNoCardIsNeeded() throws Exception {
        Session alex = loginAlex();
        // book 21 = 9.99 + 4.99 shipping = 14.98 -> 1498 points; give Alex enough
        jdbc.update("update users set gift_points = 2000 where id = ?", alex.userId());
        postJson("/api/orders", alex, orderJson(firstAddressId(alex), 1498, lines(21, 1), "{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(0.0))
                .andExpect(jsonPath("$.payment.method").value("points"))
                .andExpect(jsonPath("$.pointsEarned").value(0));
        assertThat(giftPoints(alex)).isEqualTo(2000 - 1498);
    }

    // ---------- reading orders ----------

    @Test
    void historyListsSeedOrdersNewestFirstWithCancellationEligibility() throws Exception {
        JsonNode orders = read(getJson("/api/orders", loginAlex()).andExpect(status().isOk()));
        assertThat(orders).hasSize(4);
        assertThat(orders.get(0).get("id").asText()).isEqualTo("BK-100231");
        assertThat(orders.get(0).get("cancellation").get("eligible").asBoolean()).isTrue();      // Processing, 6h old
        assertThat(orders.get(1).get("cancellation").get("eligible").asBoolean()).isFalse();     // Shipped
        assertThat(orders.get(2).get("cancellation").get("eligible").asBoolean()).isFalse();     // Delivered
    }

    @Test
    void anotherCustomerCannotSeeOrCancelMyOrder() throws Exception {
        Session other = register("Other", "other@example.com", "password123");
        getJson("/api/orders", other).andExpect(jsonPath("$.length()").value(0));
        getJson("/api/orders/BK-100231", other).andExpect(status().isNotFound());
        postJson("/api/orders/BK-100231/cancel", other, "").andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("select status from orders where order_number = 'BK-100231'", String.class)).isEqualTo("Processing");
    }

    // ---------- cancellation ----------

    @Test
    void cancellingRestoresStockAndPointsExactly() throws Exception {
        Session alex = loginAlex();
        String id = read(postJson("/api/orders", alex, orderJson(firstAddressId(alex), 500, lines(1, 1, 21, 2), VISA)))
                .get("id").asText();
        assertThat(giftPoints(alex)).isEqualTo(781);

        postJson("/api/orders/" + id + "/cancel", alex, "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Cancelled"))
                .andExpect(jsonPath("$.cancellation.eligible").value(false));

        assertThat(stock(1)).isEqualTo(25);
        assertThat(stock(21)).isEqualTo(25);
        assertThat(giftPoints(alex)).isEqualTo(1250);
        assertThat(ledgerSum(alex.userId())).isEqualTo(1250); // ledger reconciles with the cached balance

        postJson("/api/orders/" + id + "/cancel", alex, "").andExpect(status().isUnprocessableEntity()); // only once
        assertThat(giftPoints(alex)).isEqualTo(1250);
        assertThat(stock(1)).isEqualTo(25);
    }

    @Test
    void shippedDeliveredAndExpiredOrdersCannotBeCancelled() throws Exception {
        Session alex = loginAlex();
        postJson("/api/orders/BK-100198/cancel", alex, "").andExpect(status().isUnprocessableEntity()); // Shipped
        postJson("/api/orders/BK-100077/cancel", alex, "").andExpect(status().isUnprocessableEntity()); // Delivered

        // a Processing order older than 48 hours is out of the window
        jdbc.update("update orders set placed_at = now() - interval '49 hours' where order_number = 'BK-100231'");
        postJson("/api/orders/BK-100231/cancel", alex, "")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("48")));

        // ... and one placed just inside the window still works
        jdbc.update("update orders set placed_at = now() - interval '47 hours' where order_number = 'BK-100231'");
        postJson("/api/orders/BK-100231/cancel", alex, "").andExpect(status().isOk());
    }

    // ---------- buy again + recommendations ----------

    @Test
    void buyAgainListsPurchasedBooksMostRecentFirstAndSkipsCancelledOrders() throws Exception {
        Session alex = loginAlex();
        JsonNode before = read(getJson("/api/me/buy-again", alex));
        List<Long> ids = new ArrayList<>();
        before.forEach(b -> ids.add(b.get("id").asLong()));
        assertThat(ids).startsWith(9L, 21L, 5L).contains(1L, 11L, 17L, 18L).doesNotHaveDuplicates();

        postJson("/api/orders/BK-100231/cancel", alex, "").andExpect(status().isOk());
        List<Long> after = new ArrayList<>();
        read(getJson("/api/me/buy-again", alex)).forEach(b -> after.add(b.get("id").asLong()));
        assertThat(after).doesNotContain(9L, 21L);
    }

    @Test
    void recommendationsArePersonalisedOnlyWhenThereIsHistory() throws Exception {
        JsonNode alex = read(getJson("/api/me/recommendations?limit=4", loginAlex()).andExpect(status().isOk()));
        assertThat(alex.get("personalised").asBoolean()).isTrue();
        assertThat(alex.get("books")).hasSize(4);
        List<Long> bought = List.of(9L, 21L, 5L, 18L, 17L, 1L, 11L);
        alex.get("books").forEach(b -> assertThat(bought).doesNotContain(b.get("id").asLong()));

        Session newbie = register("New", "newbie@example.com", "password123");
        getJson("/api/me/recommendations", newbie)
                .andExpect(jsonPath("$.personalised").value(false))
                .andExpect(jsonPath("$.books.length()").value(0));
        getJson("/api/me/buy-again", newbie).andExpect(jsonPath("$.length()").value(0));
    }

    // ---------- concurrency ----------

    @Test
    void parallelOrdersForTheLastCopiesNeverOversell() throws Exception {
        Session alex = loginAlex();
        long address = firstAddressId(alex);
        jdbc.update("update books set stock = 5 where id = 1");
        String body = orderJson(address, 0, lines(1, 4), VISA);

        List<Integer> statuses = runInParallel(2, () ->
                postJson("/api/orders", alex, body).andReturn().getResponse().getStatus());

        assertThat(statuses).containsExactlyInAnyOrder(201, 422);
        assertThat(stock(1)).isEqualTo(1);
    }

    @Test
    void parallelOrdersCannotSpendTheSamePointsTwice() throws Exception {
        Session alex = loginAlex();
        long address = firstAddressId(alex);
        // balance 1250; each order redeems 1000 points ($10 off a $33.98 basket) -> only one may succeed
        String body = orderJson(address, 1000, lines(1, 2), VISA);

        List<Integer> statuses = runInParallel(3, () ->
                postJson("/api/orders", alex, body).andReturn().getResponse().getStatus());

        assertThat(statuses.stream().filter(s -> s == 201).count()).isEqualTo(1);
        assertThat(statuses.stream().filter(s -> s == 422).count()).isEqualTo(2);
        assertThat(giftPoints(alex)).isGreaterThanOrEqualTo(0);
        assertThat(ledgerSum(alex.userId())).isEqualTo(giftPoints(alex));
    }

    @Test
    void parallelCancelsRefundOnlyOnce() throws Exception {
        Session alex = loginAlex();
        String id = read(postJson("/api/orders", alex, orderJson(firstAddressId(alex), 500, lines(1, 1), VISA)))
                .get("id").asText();
        int afterOrder = giftPoints(alex);

        List<Integer> statuses = runInParallel(3, () ->
                postJson("/api/orders/" + id + "/cancel", alex, "").andReturn().getResponse().getStatus());

        assertThat(statuses.stream().filter(s -> s == 200).count()).isEqualTo(1);
        assertThat(afterOrder).isLessThan(1250);
        assertThat(giftPoints(alex)).isEqualTo(1250); // +500 refunded once, earned points reversed once
        assertThat(stock(1)).isEqualTo(25);
    }

    private static <T> List<T> runInParallel(int threads, Callable<T> task) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            CountDownLatch go = new CountDownLatch(1);
            List<Future<T>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    go.await();
                    return task.call();
                }));
            }
            go.countDown();
            List<T> results = new ArrayList<>();
            for (Future<T> f : futures) {
                results.add(f.get());
            }
            return results;
        } finally {
            pool.shutdownNow();
        }
    }
}
