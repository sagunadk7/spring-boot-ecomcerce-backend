package com.sagun.ecommerce_backend.repository;

import com.sagun.ecommerce_backend.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<List<Order>> findByUserId(Long userId);

    Order findByUserIdAndId(Long userId, Long orderId);
}
