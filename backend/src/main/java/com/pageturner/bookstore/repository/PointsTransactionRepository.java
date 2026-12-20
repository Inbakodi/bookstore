package com.pageturner.bookstore.repository;

import com.pageturner.bookstore.entity.PointsTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointsTransactionRepository extends JpaRepository<PointsTransaction, Long> {
}
