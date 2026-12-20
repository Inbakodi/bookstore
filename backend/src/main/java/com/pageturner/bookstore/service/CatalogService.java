package com.pageturner.bookstore.service;

import com.pageturner.bookstore.dto.BookDto;
import com.pageturner.bookstore.dto.BrandDto;
import com.pageturner.bookstore.dto.CategoryDto;
import com.pageturner.bookstore.dto.FeaturedBooksDto;
import com.pageturner.bookstore.dto.PagedResponse;
import com.pageturner.bookstore.entity.Book;
import com.pageturner.bookstore.exception.ResourceNotFoundException;
import com.pageturner.bookstore.repository.BookRepository;
import com.pageturner.bookstore.repository.BookSpecifications;
import com.pageturner.bookstore.repository.BrandRepository;
import com.pageturner.bookstore.repository.CategoryRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    /** Sort keys accepted by the API (same vocabulary as the frontend). */
    public static final List<String> SORT_KEYS = List.of("relevance", "price-asc", "price-desc", "rating", "title-asc");

    private final BookRepository books;
    private final CategoryRepository categories;
    private final BrandRepository brands;

    public CatalogService(BookRepository books, CategoryRepository categories, BrandRepository brands) {
        this.books = books;
        this.categories = categories;
        this.brands = brands;
    }

    public List<CategoryDto> getCategories() {
        return categories.findAllByOrderBySortOrderAsc().stream()
                .map(c -> new CategoryDto(c.getId(), c.getName(), c.getIcon(), c.getDescription()))
                .toList();
    }

    public List<BrandDto> getBrands() {
        return brands.findAllByOrderByNameAsc().stream()
                .map(b -> new BrandDto(b.getId(), b.getName()))
                .toList();
    }

    public PagedResponse<BookDto> searchBooks(String q, List<String> category, List<String> brand,
                                              BigDecimal minPrice, BigDecimal maxPrice, BigDecimal minRating,
                                              String sort, int page, int size) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "minPrice must not be greater than maxPrice.");
        }
        Pageable pageable = PageRequest.of(page, size, toSort(sort));
        var spec = BookSpecifications.search(q, category, brand, minPrice, maxPrice, minRating);
        return PagedResponse.of(books.findAll(spec, pageable).map(CatalogService::toDto));
    }

    public BookDto getBook(Long id) {
        return books.findById(id).map(CatalogService::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Book " + id + " was not found."));
    }

    /** Returns the requested books in the order of {@code ids}; unknown ids are skipped. */
    public List<BookDto> getBooksByIds(List<Long> ids) {
        Map<Long, Book> found = books.findAllById(ids).stream().collect(Collectors.toMap(Book::getId, Function.identity()));
        return ids.stream().distinct().map(found::get).filter(java.util.Objects::nonNull).map(CatalogService::toDto).toList();
    }

    public List<BookDto> getRelatedBooks(Long id, int limit) {
        Book book = books.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book " + id + " was not found."));
        return books.findRelated(id, book.getAuthor(), book.getCategory().getId(), book.getBrand().getId(),
                        PageRequest.ofSize(limit))
                .stream().map(CatalogService::toDto).toList();
    }

    public List<BookDto> getTopRated(int limit) {
        Sort sort = Sort.by(Sort.Order.desc("rating"), Sort.Order.desc("reviewCount"), Sort.Order.asc("id"));
        return books.findAll(PageRequest.of(0, limit, sort)).map(CatalogService::toDto).getContent();
    }

    public FeaturedBooksDto getFeatured() {
        return new FeaturedBooksDto(
                books.findByBestsellerTrueOrderByIdAsc().stream().map(CatalogService::toDto).toList(),
                books.findByNewArrivalTrueOrderByIdAsc().stream().map(CatalogService::toDto).toList());
    }

    private static Sort toSort(String sort) {
        String key = (sort == null || sort.isBlank()) ? "relevance" : sort;
        Sort byId = Sort.by(Sort.Order.asc("id"));
        return switch (key) {
            case "relevance" -> byId;
            case "price-asc" -> Sort.by(Sort.Order.asc("price")).and(byId);
            case "price-desc" -> Sort.by(Sort.Order.desc("price")).and(byId);
            case "rating" -> Sort.by(Sort.Order.desc("rating"), Sort.Order.desc("reviewCount")).and(byId);
            case "title-asc" -> Sort.by(Sort.Order.asc("title").ignoreCase()).and(byId);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unknown sort '" + sort + "'. Allowed: " + String.join(", ", SORT_KEYS));
        };
    }

    static BookDto toDto(Book b) {
        return new BookDto(b.getId(), b.getTitle(), b.getAuthor(), b.getCategory().getId(), b.getBrand().getName(),
                b.getPrice(), b.getRating(), b.getReviewCount(), List.of(b.getCoverFrom(), b.getCoverTo()),
                b.getPages(), b.getPublishedYear(), b.getDescription(), b.getStock(), b.isBestseller(),
                b.isNewArrival());
    }
}
