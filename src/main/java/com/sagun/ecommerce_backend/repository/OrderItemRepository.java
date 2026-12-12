package com.sagun.ecommerce_backend.repository;

import com.sagun.ecommerce_backend.entity.OrderItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.Optional;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    @EntityGraph(attributePaths = {"order"})
    Page<OrderItem> findByVendorId(Long vendorId, Pageable pageable);

    Optional<OrderItem> findByIdAndVendorId(Long id, Long vendorId);

}
