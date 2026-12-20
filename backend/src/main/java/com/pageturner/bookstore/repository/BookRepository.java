package com.pageturner.bookstore.repository;

import com.pageturner.bookstore.entity.Book;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

/** Every read loads category and brand in the same query (entity graph) to avoid N+1 selects. */
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    @Override
    @EntityGraph(attributePaths = {"category", "brand"})
    Optional<Book> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"category", "brand"})
    List<Book> findAllById(Iterable<Long> ids);

    @Override
    @EntityGraph(attributePaths = {"category", "brand"})
    Page<Book> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"category", "brand"})
    Page<Book> findAll(Specification<Book> spec, Pageable pageable);

    /**
     * Loads books with a row lock, ordered by id (a consistent lock order avoids deadlocks between
     * concurrent orders). Used when placing / cancelling orders so stock can't be oversold.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id in :ids order by b.id")
    List<Book> lockAllByIdOrdered(@Param("ids") java.util.Collection<Long> ids);


    @EntityGraph(attributePaths = {"category", "brand"})
    List<Book> findByBestsellerTrueOrderByIdAsc();

    @EntityGraph(attributePaths = {"category", "brand"})
    List<Book> findByNewArrivalTrueOrderByIdAsc();

    /**
     * Books related to a given one. Score: same author 3, same category 2, same brand 1 (score must be &gt; 0);
     * ties are broken by rating.
     */
    @EntityGraph(attributePaths = {"category", "brand"})
    @Query("""
            select b from Book b
            where b.id <> :id
              and (b.author = :author or b.category.id = :categoryId or b.brand.id = :brandId)
            order by (case when b.author = :author then 3 else 0 end
                    + case when b.category.id = :categoryId then 2 else 0 end
                    + case when b.brand.id = :brandId then 1 else 0 end) desc,
                     b.rating desc, b.id asc
            """)
    List<Book> findRelated(@Param("id") Long id,
                           @Param("author") String author,
                           @Param("categoryId") String categoryId,
                           @Param("brandId") Long brandId,
                           Pageable pageable);
}
