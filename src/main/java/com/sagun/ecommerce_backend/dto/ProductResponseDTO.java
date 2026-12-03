package com.sagun.ecommerce_backend.dto;

import com.sagun.ecommerce_backend.entity.Product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponseDTO(
        Long id,
        String productName,
        String description,
        BigDecimal price,
        String currency,
        Integer stockQuantity,
        boolean inStock,
        Instant createdAt,
        Instant updatedAt
) {
    public static ProductResponseDTO from(Product product){
        return new ProductResponseDTO(
          product.getId(),
          product.getName(),
          product.getDescription(),
          product.getPrice(),
          product.getCurrency(),
          product.getStockQuantity(),
          product.getStockQuantity() != null && product.getStockQuantity() > 0,
          product.getCreatedAt(),
          product.getUpdateAt()
        );
    }
}
