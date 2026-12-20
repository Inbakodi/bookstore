package com.pageturner.bookstore.controller;

import com.pageturner.bookstore.dto.BookDto;
import com.pageturner.bookstore.dto.BrandDto;
import com.pageturner.bookstore.dto.CategoryDto;
import com.pageturner.bookstore.dto.FeaturedBooksDto;
import com.pageturner.bookstore.dto.PagedResponse;
import com.pageturner.bookstore.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Catalog", description = "Public, read-only book catalogue")
public class CatalogController {

    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/categories")
    @Operation(summary = "List book categories")
    public List<CategoryDto> categories() {
        return catalog.getCategories();
    }

    @GetMapping("/brands")
    @Operation(summary = "List brands (publishers)")
    public List<BrandDto> brands() {
        return catalog.getBrands();
    }

    @GetMapping("/books")
    @Operation(summary = "Search, filter, sort and page books",
            description = "All filters are optional. `category` and `brand` can be repeated (OR within a filter, AND across filters). "
                    + "`q` matches title, author or brand (case-insensitive).")
    public PagedResponse<BookDto> search(
            @Parameter(description = "Free-text search") @RequestParam(required = false) @Size(max = 100) String q,
            @Parameter(description = "Category ids, e.g. category=fiction&category=scifi") @RequestParam(required = false) List<String> category,
            @Parameter(description = "Brand names, repeatable") @RequestParam(required = false) List<String> brand,
            @RequestParam(required = false) @DecimalMin("0") BigDecimal minPrice,
            @RequestParam(required = false) @DecimalMin("0") BigDecimal maxPrice,
            @RequestParam(required = false) @DecimalMin("0") @DecimalMax("5") BigDecimal minRating,
            @Parameter(description = "Sort order", schema = @Schema(allowableValues = {"relevance", "price-asc", "price-desc", "rating", "title-asc"}, defaultValue = "relevance"))
            @RequestParam(defaultValue = "relevance") String sort,
            @Parameter(description = "Zero-based page index") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size (1-100)") @RequestParam(defaultValue = "24") @Min(1) @Max(100) int size) {
        return catalog.searchBooks(q, category, brand, minPrice, maxPrice, minRating, sort, page, size);
    }

    @GetMapping("/books/featured")
    @Operation(summary = "Bestsellers and new arrivals for the home page")
    public FeaturedBooksDto featured() {
        return catalog.getFeatured();
    }

    @GetMapping("/books/top-rated")
    @Operation(summary = "Highest-rated books (recommendation fallback for visitors without order history)")
    public List<BookDto> topRated(@RequestParam(defaultValue = "4") @Min(1) @Max(24) int limit) {
        return catalog.getTopRated(limit);
    }

    @GetMapping("/books/by-ids")
    @Operation(summary = "Fetch several books by id, in the requested order",
            description = "Unknown ids are skipped. Example: /api/books/by-ids?ids=1,9,21")
    public List<BookDto> byIds(@RequestParam @Size(min = 1, max = 50) List<Long> ids) {
        return catalog.getBooksByIds(ids);
    }

    @GetMapping("/books/{id}")
    @Operation(summary = "Book details", description = "Returns 404 (problem+json) if the book does not exist.")
    public BookDto book(@PathVariable Long id) {
        return catalog.getBook(id);
    }

    @GetMapping("/books/{id}/related")
    @Operation(summary = "Related books",
            description = "Ranked by shared author (3), category (2) and brand (1), then by rating.")
    public List<BookDto> related(@PathVariable Long id, @RequestParam(defaultValue = "4") @Min(1) @Max(24) int limit) {
        return catalog.getRelatedBooks(id, limit);
    }
}
