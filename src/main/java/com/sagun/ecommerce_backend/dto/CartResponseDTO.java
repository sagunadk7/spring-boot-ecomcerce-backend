package com.sagun.ecommerce_backend.dto;

import com.sagun.ecommerce_backend.entity.Cart;

import java.math.BigDecimal;
import java.util.List;

public record CartResponseDTO(

        Long cartId,
        Long userId,
        List<CartItemResponse> items,
        int totalItems,
        BigDecimal totalPrice,
        List<String> currencies,
        boolean isEmpty,
        String message,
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
        String message;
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
        boolean isEmpty = itemResponses.isEmpty();
        if(isEmpty){
            message = "Your shopping cart is empty. Start adding products";
        } else if (issues != null && !issues.isEmpty()) {
            message = "Card updated with some items rejected";
        } else {
            message = "Cart retrieved successfully";
        }
        return new CartResponseDTO(
                cart.getId(),
                cart.getUserId(),
                itemResponses,
                itemResponses.stream()
                        .mapToInt(CartItemResponse::quantity)
                        .sum(),
                total,
                currencies,
                isEmpty,
                message,
                issues == null ? List.of():List.copyOf(issues));
    }

    public static CartResponseDTO empty(List<CartIssue> issues) {
        return empty(null,null,issues);
    }

    public static CartResponseDTO empty(
            Long cartId,
            Long userId,
            List<CartIssue> issues
    ){
     return new CartResponseDTO(
             cartId,
             userId,
             List.of(),
             0,
             BigDecimal.ZERO,
             null,
             true,
             "Your shopping cart is empty. Start adding products",
             issues
     );
    }

    public static CartResponseDTO ofSingleItemFrom(Long cartItemId, Cart cart, List<String> currencies, List<CartIssue> issues){
        String message;
        boolean cartIsEmpty = cart.getItems().isEmpty();
        List<CartItemResponse> itemResponses= cart.getItems().stream()
                .filter(cartItem -> cartItem.getId().equals(cartItemId))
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
        boolean itemNotFound = itemResponses.isEmpty();
        if(cartIsEmpty){
                message = "Your shopping cart is empty. Start adding products";

        } else if (itemNotFound) {
            message = "Your shopping cart does not have item with id "+ cartItemId;
        } else if (issues != null && !issues.isEmpty()) {
            message = "Card updated with some items rejected";
        } else  {
            message = "Cart item retrieved successfully";
        }
        return new CartResponseDTO(
                cart.getId(),
                cart.getUserId(),
                itemResponses,
                itemResponses.stream()
                        .mapToInt(CartItemResponse::quantity)
                        .sum(),
                total,
                currencies,
                cartIsEmpty,
                message,
                issues == null ? List.of():List.copyOf(issues));
    }

}
