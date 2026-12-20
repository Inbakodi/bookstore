package com.pageturner.bookstore.service;

import com.pageturner.bookstore.dto.BookDto;
import com.pageturner.bookstore.dto.RecommendationsDto;
import com.pageturner.bookstore.entity.Book;
import com.pageturner.bookstore.entity.Order;
import com.pageturner.bookstore.entity.OrderItem;
import com.pageturner.bookstore.entity.OrderStatus;
import com.pageturner.bookstore.repository.BookRepository;
import com.pageturner.bookstore.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Content-based recommendations from order history (same weights as the frontend mock):
 * score = 3 x category matches + 4 x author matches + 1 x brand matches + rating / 5,
 * over books the customer has not bought. Cancelled orders are ignored.
 */
@Service
@Transactional(readOnly = true)
public class RecommendationService {

    private final OrderRepository orders;
    private final BookRepository books;

    public RecommendationService(OrderRepository orders, BookRepository books) {
        this.orders = orders;
        this.books = books;
    }

    public RecommendationsDto recommendations(Long userId, int limit) {
        List<Order> history = orders.findByUserIdAndStatusNot(userId, OrderStatus.CANCELLED);
        Set<Long> purchasedIds = history.stream().flatMap(o -> o.getItems().stream()).map(OrderItem::getBookId)
                .collect(Collectors.toSet());
        if (purchasedIds.isEmpty()) {
            return new RecommendationsDto(List.of(), false);
        }

        Map<String, Integer> byCategory = new HashMap<>();
        Map<String, Integer> byAuthor = new HashMap<>();
        Map<String, Integer> byBrand = new HashMap<>();
        for (Book b : books.findAllById(purchasedIds)) {
            byCategory.merge(b.getCategory().getId(), 1, Integer::sum);
            byAuthor.merge(b.getAuthor(), 1, Integer::sum);
            byBrand.merge(b.getBrand().getName(), 1, Integer::sum);
        }

        List<BookDto> picks = books.findAll(Pageable.unpaged()).stream()
                .filter(b -> !purchasedIds.contains(b.getId()))
                .map(b -> Map.entry(b, score(b, byCategory, byAuthor, byBrand)))
                .sorted(Map.Entry.<Book, BigDecimal>comparingByValue().reversed()
                        .thenComparing(e -> e.getKey().getId()))
                .limit(limit)
                .map(e -> CatalogService.toDto(e.getKey()))
                .toList();
        return new RecommendationsDto(picks, true);
    }

    private static BigDecimal score(Book b, Map<String, Integer> cat, Map<String, Integer> author, Map<String, Integer> brand) {
        BigDecimal s = BigDecimal.valueOf(cat.getOrDefault(b.getCategory().getId(), 0) * 3L
                + author.getOrDefault(b.getAuthor(), 0) * 4L
                + brand.getOrDefault(b.getBrand().getName(), 0));
        return s.add(b.getRating().divide(BigDecimal.valueOf(5), 4, java.math.RoundingMode.HALF_UP));
    }

}
