package com.sagun.ecommerce_backend.dto;

import com.sagun.ecommerce_backend.entity.Cart;

import java.math.BigDecimal;
import java.util.List;

public record CartResponseDTO(

        Long cartId,
        Long userId,
        List<CartItemResponse> items,
        BigDecimal totalPrice,
        List<String> currencies,
        List<CartIssue> issues

) {
    public  record CartItemResponse (
            Long cartItemId,
            Long productId,
            String productName,
            BigDecimal unitPrice,
            Integer quantity,
            BigDecimal subtotal,
            String currency
    ){}

    public record CartIssue(
            Long productId,
            String reason,
            int requestedQty,
            Integer availableStock
    ){}
    public static CartResponseDTO from (Cart cart, List<String> currencies, List<CartIssue> issues ){
        List<CartItemResponse> itemResponses= cart.getItems().stream()
                .map(item -> {
                    BigDecimal price = item.getProduct().getPrice();
                    BigDecimal subTotal = price.multiply(BigDecimal.valueOf(item.getQuantity()));
                    return new CartItemResponse(
                            item.getId(),
                            item.getProduct().getId(),
                            item.getProduct().getName(),
                            price,
                            item.getQuantity(),
                            subTotal,
                            item.getProduct().getCurrency()
                    );
                })
                .toList();
        BigDecimal total = itemResponses.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponseDTO(
                cart.getId(),
                cart.getUserId(),
                itemResponses,
                total,
                currencies,
                issues);
    }

}
