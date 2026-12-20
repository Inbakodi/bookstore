package com.pageturner.bookstore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String author;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id")
    private Brand brand;

    private BigDecimal price;

    private BigDecimal rating;

    @Column(name = "review_count")
    private int reviewCount;

    @Column(name = "cover_from")
    private String coverFrom;

    @Column(name = "cover_to")
    private String coverTo;

    private Integer pages;

    @Column(name = "published_year")
    private Integer publishedYear;

    @Column(columnDefinition = "text")
    private String description;

    private int stock;

    private boolean bestseller;

    @Column(name = "is_new")
    private boolean newArrival;

    @Column(name = "created_at")
    private Instant createdAt;

    protected Book() {
        // for JPA
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Category getCategory() {
        return category;
    }

    public Brand getBrand() {
        return brand;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public String getCoverFrom() {
        return coverFrom;
    }

    public String getCoverTo() {
        return coverTo;
    }

    public Integer getPages() {
        return pages;
    }

    public Integer getPublishedYear() {
        return publishedYear;
    }

    public String getDescription() {
        return description;
    }

    public int getStock() {
        return stock;
    }

    public boolean isBestseller() {
        return bestseller;
    }

    public boolean isNewArrival() {
        return newArrival;
    }

    public void decreaseStock(int quantity) {
        this.stock -= quantity;
    }

    public void increaseStock(int quantity) {
        this.stock += quantity;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
