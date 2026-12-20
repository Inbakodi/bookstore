package com.pageturner.bookstore.repository;

import com.pageturner.bookstore.entity.Address;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUserIdOrderByIdAsc(Long userId);

    /** Ownership-scoped lookup: another user's address id simply yields "not found". */
    Optional<Address> findByIdAndUserId(Long id, Long userId);
}
