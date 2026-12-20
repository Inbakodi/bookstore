package com.pageturner.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

/**
 * Book as consumed by the React app. Field names deliberately mirror the frontend mock data
 * (reviews, year, isNew, cover as [from, to]) so wiring the UI later is a thin mapping.
 */
@Schema(description = "A book in the catalogue")
public record BookDto(
        Long id,
        String title,
        String author,
        @Schema(description = "Category id (slug)", example = "fiction") String category,
        @Schema(description = "Brand / publisher name", example = "Harbor Press") String brand,
        BigDecimal price,
        BigDecimal rating,
        @Schema(description = "Number of reviews") int reviews,
        @Schema(description = "Generated cover gradient colours [from, to]", example = "[\"#1f3a5f\", \"#4f7cac\"]")
        List<String> cover,
        Integer pages,
        Integer year,
        String description,
        int stock,
        boolean bestseller,
        boolean isNew) {
}
