package com.pageturner.bookstore.repository;

import com.pageturner.bookstore.entity.Book;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/** Composable filters for the book search endpoint. All parameters are optional (null / empty = ignored). */
public final class BookSpecifications {

    private BookSpecifications() {
    }

    public static Specification<Book> search(String q,
                                             List<String> categoryIds,
                                             List<String> brandNames,
                                             BigDecimal minPrice,
                                             BigDecimal maxPrice,
                                             BigDecimal minRating) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();

            if (q != null && !q.isBlank()) {
                String pattern = "%" + escapeLike(q.trim().toLowerCase(Locale.ROOT)) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern, '\\'),
                        cb.like(cb.lower(root.get("author")), pattern, '\\'),
                        cb.like(cb.lower(root.get("brand").get("name")), pattern, '\\')));
            }
            if (categoryIds != null && !categoryIds.isEmpty()) {
                predicates.add(root.get("category").get("id").in(categoryIds));
            }
            if (brandNames != null && !brandNames.isEmpty()) {
                predicates.add(root.get("brand").get("name").in(brandNames));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (minRating != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("rating"), minRating));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }

    /** Escape LIKE wildcards so user input such as "100%" is matched literally. */
    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
