package com.sagun.ecommerce_backend.dto;

import jakarta.validation.constraints.*;


import java.math.BigDecimal;

public record UpdateProductRequestDTO(

        @NotBlank
        @Size(min = 5 , max = 100, message = "Product name must be between 5 and 100")
        String productName,

        @Pattern(regexp = ".*\\s.*", message = "Description cannot be blank if provided")
        @Size(max = 500, message = "Description can't  exceed 500 characters")
        String description,

        @Positive(message = "Price must be greater than zero")
        @Digits(integer = 8 , fraction = 2, message = "Price can have at most 2 decimal places")
        BigDecimal price,

        @Size(min = 3, max = 3, message = "Currency must be a 3-digit ISO  code")
        String currency,

        @PositiveOrZero(message = "Stock quantity can not be negative")
        int stockQuantity
) {}
