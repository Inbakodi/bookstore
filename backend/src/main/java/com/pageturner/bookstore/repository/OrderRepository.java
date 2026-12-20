package com.pageturner.bookstore.repository;

import com.pageturner.bookstore.entity.Order;
import com.pageturner.bookstore.entity.OrderStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = "items")
    List<Order> findByUserIdOrderByPlacedAtDesc(Long userId);

    /** Ownership-scoped: another customer's order number yields "not found". */
    @EntityGraph(attributePaths = "items")
    Optional<Order> findByOrderNumberAndUserId(String orderNumber, Long userId);

    /** Same lookup, but takes a row lock so two concurrent cancellations cannot both succeed. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.orderNumber = :orderNumber and o.userId = :userId")
    Optional<Order> lockByOrderNumberAndUserId(@Param("orderNumber") String orderNumber, @Param("userId") Long userId);

    @EntityGraph(attributePaths = "items")
    List<Order> findByUserIdAndStatusNot(Long userId, OrderStatus status);

    @Query(value = "select nextval('order_number_seq')", nativeQuery = true)
    long nextOrderSequence();
}
