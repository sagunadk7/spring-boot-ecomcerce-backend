package com.sagun.ecommerce_backend.dto;

import com.sagun.ecommerce_backend.entity.Order;
import com.sagun.ecommerce_backend.entity.OrderItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;


public record OrderResponseDTO (
        Long orderId,
        String status,
        List<String> currencies,
        BigDecimal totalAmount,
        Instant createdAt,
        List<OrderItemResponseDTO> items
){
    public record OrderItemResponseDTO(
            String productName,
            int quantity,
            BigDecimal unitPrice,
            String currency,
            BigDecimal lineTotal

    ){}

    public static OrderResponseDTO from(Order order){
        List<OrderItem> items1 = order.getItems();
        List<OrderItemResponseDTO> orderItemResponseDTOS = items1.stream()
                .filter(Objects::nonNull)
                .map(orderItem -> new OrderItemResponseDTO(
                        orderItem.getProductName(),
                        orderItem.getQuantity(),
                        orderItem.getUnitPrice(),
                        orderItem.getCurrency(),
                        orderItem.getUnitPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()))

                ))
                .toList();
        BigDecimal totalAmount = orderItemResponseDTOS.stream()
                .map(orderItemResponseDTO -> orderItemResponseDTO.lineTotal)
                .reduce((a, b) -> a.add(b)).orElseGet(() -> BigDecimal.ZERO);


        List<String> currencies = orderItemResponseDTOS.stream()
                .map(item -> item.currency()).distinct().toList();
        return new OrderResponseDTO(
                order.getId(),
                order.getStatus(),
                currencies,
                totalAmount,
                order.getCreatedAt(),
                orderItemResponseDTOS
        );
    }
}
