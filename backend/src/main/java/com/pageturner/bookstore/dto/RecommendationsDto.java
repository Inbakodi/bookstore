package com.pageturner.bookstore.dto;

import java.util.List;

/** {@code personalised=false} means the customer has no order history yet (the UI shows a generic fallback). */
public record RecommendationsDto(List<BookDto> books, boolean personalised) {
}
