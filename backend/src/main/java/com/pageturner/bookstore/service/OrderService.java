package com.pageturner.bookstore.service;

import com.pageturner.bookstore.dto.AddressDto;
import com.pageturner.bookstore.dto.OrderDto;
import com.pageturner.bookstore.dto.PlaceOrderRequest;
import com.pageturner.bookstore.entity.Address;
import com.pageturner.bookstore.entity.Book;
import com.pageturner.bookstore.entity.Order;
import com.pageturner.bookstore.entity.OrderItem;
import com.pageturner.bookstore.entity.OrderStatus;
import com.pageturner.bookstore.entity.PaymentSummary;
import com.pageturner.bookstore.entity.PointsTransaction;
import com.pageturner.bookstore.entity.PointsTransaction.Reason;
import com.pageturner.bookstore.entity.ShippingAddress;
import com.pageturner.bookstore.entity.User;
import com.pageturner.bookstore.exception.BusinessRuleException;
import com.pageturner.bookstore.exception.ResourceNotFoundException;
import com.pageturner.bookstore.repository.AddressRepository;
import com.pageturner.bookstore.repository.BookRepository;
import com.pageturner.bookstore.repository.OrderRepository;
import com.pageturner.bookstore.repository.PointsTransactionRepository;
import com.pageturner.bookstore.repository.UserRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Order placement, history and cancellation. Every rule that affects money, stock or points is enforced
 * here on the server, inside a single transaction, regardless of what the client displays.
 */
@Service
public class OrderService {

    private final OrderRepository orders;
    private final BookRepository books;
    private final UserRepository users;
    private final AddressRepository addresses;
    private final PointsTransactionRepository ledger;
    private final Clock clock;

    public OrderService(OrderRepository orders, BookRepository books, UserRepository users,
                        AddressRepository addresses, PointsTransactionRepository ledger, Clock clock) {
        this.orders = orders;
        this.books = books;
        this.users = users;
        this.addresses = addresses;
        this.ledger = ledger;
        this.clock = clock;
    }

    @Transactional
    public OrderDto placeOrder(Long userId, PlaceOrderRequest req) {
        // Lock the customer row first: serialises this customer's concurrent checkouts so gift points can't be double-spent.
        User user = users.findByIdForUpdate(userId).orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Address address = addresses.findByIdAndUserId(req.addressId(), userId)
                .orElseThrow(() -> new BusinessRuleException("The selected delivery address was not found."));

        // Merge duplicate lines (same book twice) into one quantity, preserving order.
        Map<Long, Integer> wanted = new LinkedHashMap<>();
        req.items().forEach(l -> wanted.merge(l.bookId(), l.quantity(), Integer::sum));
        if (wanted.values().stream().anyMatch(qty -> qty > 20)) {
            throw new BusinessRuleException("You can order at most 20 copies of a single book.");
        }

        // Lock + load the books (ordered by id to avoid deadlocks) and check stock using the SERVER's prices.
        Map<Long, Book> found = books.lockAllByIdOrdered(wanted.keySet()).stream()
                .collect(Collectors.toMap(Book::getId, b -> b));
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> e : wanted.entrySet()) {
            Book b = found.get(e.getKey());
            if (b == null) {
                throw new BusinessRuleException("Book " + e.getKey() + " no longer exists.");
            }
            if (b.getStock() < e.getValue()) {
                throw new BusinessRuleException("Only " + b.getStock() + " cop" + (b.getStock() == 1 ? "y" : "ies")
                        + " of \"" + b.getTitle() + "\" left in stock.");
            }
            subtotal = subtotal.add(b.getPrice().multiply(BigDecimal.valueOf(e.getValue())));
        }

        // Gift points: validated against the real balance and the real order value.
        int points = req.pointsToRedeem() == null ? 0 : req.pointsToRedeem();
        BigDecimal beforePoints = PricingRules.totals(subtotal, 0).total();
        int maxPoints = PricingRules.maxRedeemablePoints(user.getGiftPoints(), beforePoints);
        if (points > maxPoints) {
            throw new BusinessRuleException("You can redeem at most " + maxPoints + " points on this order.");
        }
        PricingRules.Totals totals = PricingRules.totals(subtotal, points);

        // Payment: a card is only needed (and only recorded) when something is left to pay.
        PaymentSummary payment;
        if (totals.total().signum() == 0) {
            payment = new PaymentSummary("points", "Gift points", "");
        } else {
            PlaceOrderRequest.PaymentInfo p = req.payment();
            if (p.method() == null || p.last4() == null) {
                throw new BusinessRuleException("A credit or debit card payment (method and last4) is required.");
            }
            payment = new PaymentSummary(p.method(), p.brand() == null || p.brand().isBlank() ? "Card" : p.brand(), p.last4());
        }

        Order order = new Order("BK-" + orders.nextOrderSequence(), userId, Instant.now(clock), totals.subtotal(),
                totals.shipping(), points, totals.pointsDiscount(), totals.total(), ShippingAddress.from(address), payment);
        wanted.forEach((id, qty) -> {
            Book b = found.get(id);
            order.addItem(new OrderItem(id, b.getTitle(), b.getPrice(), qty));
            b.decreaseStock(qty);
        });
        orders.saveAndFlush(order);

        // Points: redeem first, then earn 1 per whole dollar paid (matches the UI).
        int earned = PricingRules.pointsEarned(totals.total());
        if (points > 0) {
            ledger.save(new PointsTransaction(userId, order.getId(), -points, Reason.REDEEMED));
        }
        if (earned > 0) {
            ledger.save(new PointsTransaction(userId, order.getId(), earned, Reason.EARNED));
        }
        user.setGiftPoints(user.getGiftPoints() - points + earned);

        return toDto(order, earned);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> list(Long userId) {
        Map<Long, Integer> earned = ledger.sumByOrderForUser(userId, Reason.EARNED).stream()
                .collect(Collectors.toMap(r -> (Long) r[0], r -> ((Number) r[1]).intValue()));
        return orders.findByUserIdOrderByPlacedAtDesc(userId).stream()
                .map(o -> toDto(o, earned.getOrDefault(o.getId(), 0))).toList();
    }

    @Transactional(readOnly = true)
    public OrderDto get(Long userId, String orderNumber) {
        Order o = orders.findByOrderNumberAndUserId(orderNumber, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + orderNumber + " was not found."));
        return toDto(o, earnedFor(o));
    }

    @Transactional
    public OrderDto cancel(Long userId, String orderNumber) {
        User user = users.findByIdForUpdate(userId).orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Order order = orders.lockByOrderNumberAndUserId(orderNumber, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + orderNumber + " was not found."));

        Instant now = Instant.now(clock);
        CancellationPolicy.Eligibility e = CancellationPolicy.check(order.getStatus(), order.getPlacedAt(), now);
        if (!e.eligible()) {
            throw new BusinessRuleException(e.reason());
        }

        order.cancel(now);

        // Return stock (locked in id order, same as placing).
        List<Long> ids = order.getItems().stream().map(OrderItem::getBookId).distinct().sorted().toList();
        Map<Long, Book> found = books.lockAllByIdOrdered(ids).stream().collect(Collectors.toMap(Book::getId, b -> b));
        order.getItems().forEach(i -> {
            Book b = found.get(i.getBookId());
            if (b != null) {
                b.increaseStock(i.getQuantity());
            }
        });

        // Points: give back what was redeemed and take back what the order earned (never below zero).
        int refund = order.getPointsUsed();
        int earned = earnedFor(order);   // from the ledger, so seed orders (no ledger rows) reverse nothing
        int reversal = Math.min(earned, user.getGiftPoints() + refund);
        if (refund > 0) {
            ledger.save(new PointsTransaction(userId, order.getId(), refund, Reason.REFUND));
        }
        if (reversal > 0) {
            ledger.save(new PointsTransaction(userId, order.getId(), -reversal, Reason.EARNED_REVERSAL));
        }
        user.setGiftPoints(user.getGiftPoints() + refund - reversal);

        return toDto(order, earned);
    }

    /** Distinct purchased book ids (cancelled orders excluded), most recent first. Used by Buy Again. */
    @Transactional(readOnly = true)
    public List<Long> purchasedBookIds(Long userId) {
        return orders.findByUserIdAndStatusNot(userId, OrderStatus.CANCELLED).stream()
                .sorted((a, b) -> b.getPlacedAt().compareTo(a.getPlacedAt()))
                .flatMap(o -> o.getItems().stream().map(OrderItem::getBookId))
                .distinct()
                .toList();
    }

    /** Points this order actually earned, according to the ledger (0 for orders that pre-date the ledger). */
    private int earnedFor(Order o) {
        return ledger.sumForOrder(o.getId(), Reason.EARNED);
    }

    private OrderDto toDto(Order o, int earned) {
        var a = o.getAddress();
        var p = o.getPayment();
        CancellationPolicy.Eligibility e = CancellationPolicy.check(o.getStatus(), o.getPlacedAt(), Instant.now(clock));
        return new OrderDto(
                o.getOrderNumber(), o.getPlacedAt(), o.getStatus().label(),
                o.getItems().stream().map(i -> new OrderDto.Item(i.getBookId(), i.getTitle(), i.getUnitPrice(), i.getQuantity())).toList(),
                o.getSubtotal(), o.getShipping(), o.getPointsUsed(), o.getPointsDiscount(), o.getTotal(), earned,
                new AddressDto(null, a.getLabel(), a.getFullName(), a.getLine1(), a.getCity(), a.getState(),
                        a.getPostalCode(), a.getCountry(), a.getPhone()),
                new OrderDto.Payment(p.getMethod(), p.getBrand(), p.getLast4()),
                new OrderDto.Cancellation(e.eligible(), e.reason(), CancellationPolicy.deadline(o.getPlacedAt()), o.getCancelledAt()));
    }
}
