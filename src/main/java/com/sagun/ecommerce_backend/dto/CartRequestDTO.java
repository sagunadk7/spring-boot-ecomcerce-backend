package com.sagun.ecommerce_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartRequestDTO(

        @NotNull(message = "Product id is required")
        @Positive(message = "Product id must be positive")
        Long productId,


        @NotNull(message = "Quantity cannot be blank if provided")
        @Min(value = 1, message = "Quantity must be at least 1")
        Integer quantity

) {}
