package com.pageturner.bookstore.dto;

import java.util.List;
import org.springframework.data.domain.Page;

/** Stable, minimal page envelope (avoids serialising Spring's PageImpl internals). */
public record PagedResponse<T>(List<T> items, int page, int size, long totalElements, int totalPages) {

    public static <T> PagedResponse<T> of(Page<T> page) {
        return new PagedResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
