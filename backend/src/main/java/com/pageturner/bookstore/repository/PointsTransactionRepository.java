package com.pageturner.bookstore.repository;

import com.pageturner.bookstore.entity.PointsTransaction;
import com.pageturner.bookstore.entity.PointsTransaction.Reason;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PointsTransactionRepository extends JpaRepository<PointsTransaction, Long> {

    /** Points of one kind recorded against one order (0 if none). */
    @Query("select coalesce(sum(p.points), 0) from PointsTransaction p where p.orderId = :orderId and p.reason = :reason")
    int sumForOrder(@Param("orderId") Long orderId, @Param("reason") Reason reason);

    /** [orderId, points] pairs for all of a customer's orders - avoids one query per order in the history list. */
    @Query("select p.orderId, sum(p.points) from PointsTransaction p "
            + "where p.userId = :userId and p.reason = :reason and p.orderId is not null group by p.orderId")
    List<Object[]> sumByOrderForUser(@Param("userId") Long userId, @Param("reason") Reason reason);
}
