package com.sagun.ecommerce_backend.dto;

import com.sagun.ecommerce_backend.entity.Product;
import com.sagun.ecommerce_backend.enums.ProductCategory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

public record ProductResponseDTO(
        Long productId,
        String productName,
        String description,
        Set<ProductCategory> categories,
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
          product.getCategories(),
          product.getPrice(),
          product.getCurrency(),
          product.getStockQuantity(),
          product.getStockQuantity() != null && product.getStockQuantity() > 0,
          product.getCreatedAt(),
          product.getUpdateAt()
        );
    }
}
