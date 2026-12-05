package com.sagun.ecommerce_backend.dto;

import com.sagun.ecommerce_backend.enums.ProductCategory;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.*;


import java.math.BigDecimal;
import java.util.Set;

public record UpdateProductRequestDTO(

        @Size(min = 5 , max = 100, message = "Product name must be between 5 and 100")
        String productName,

        @Pattern(regexp = ".*\\s.*", message = "Description cannot be blank if provided")
        @Size(max = 500, message = "Description can't  exceed 500 characters")
        String description,

        @Positive(message = "Price must be greater than zero")
        @Digits(integer = 8 , fraction = 2, message = "Price can have at most 2 decimal places")
        BigDecimal price,

        @Nullable
        Set<ProductCategory> categories,

        @Size(min = 3, max = 3, message = "Currency must be a 3-digit ISO  code")
        String currency,


        @PositiveOrZero(message = "Stock quantity can not be negative")
        Integer stockQuantity
) {}
