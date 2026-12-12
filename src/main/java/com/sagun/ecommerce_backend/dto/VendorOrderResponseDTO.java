package com.sagun.ecommerce_backend.dto;

import com.sagun.ecommerce_backend.entity.BaseEntity;
import com.sagun.ecommerce_backend.entity.OrderItem;
import com.sagun.ecommerce_backend.enums.OrderItemStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record VendorOrderResponseDTO(
        Long orderItemId,
        Long orderId,
        String orderNumber,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal,
        String currency,
        OrderItemStatus status,
        Instant orderedAt
) {
    public static VendorOrderResponseDTO from(OrderItem item){
        return new VendorOrderResponseDTO(
                item.getId(),
                item.getOrder().getId(),
                item.getOrder().getNumber(),
                item.getProductName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())),
                item.getCurrency(),
                item.getStatus(),
                item.getCreatedAt()
        );
    }
}
