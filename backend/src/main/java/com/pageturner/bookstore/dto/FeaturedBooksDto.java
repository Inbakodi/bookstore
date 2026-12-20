package com.pageturner.bookstore.dto;

import java.util.List;

public record FeaturedBooksDto(List<BookDto> bestsellers, List<BookDto> newArrivals) {
}
