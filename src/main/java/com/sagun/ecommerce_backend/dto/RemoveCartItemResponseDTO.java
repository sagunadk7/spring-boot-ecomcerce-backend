package com.sagun.ecommerce_backend.dto;

import java.math.BigDecimal;

public record RemoveCartItemResponseDTO(
        Long requestedToRemoveProductId,
        Long removedProductId,
        int remainingTotalItems,
        BigDecimal updatedTotalPrice,
        String message
) {
}
