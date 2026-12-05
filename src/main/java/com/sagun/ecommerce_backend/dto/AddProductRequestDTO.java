package com.sagun.ecommerce_backend.dto;

import com.sagun.ecommerce_backend.enums.ProductCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Set;

public record AddProductRequestDTO(
        @NotBlank(message = "product name can't be blank")
        @Size(min = 5, max = 100, message = "Product name must be between 5 and 100")
        String productName,

        @Pattern(regexp = ".*\\S.*",message = "Description cannot be blank if provided ")
        @Size(max = 500, message = "Description can't exceed 500 characters")
        String description,

        @NotEmpty(message = "Product must have at least one category")
        Set<ProductCategory> categories,

        @NotNull(message = "Price can't be null")
        @Positive(message = "Price must be greater than zero")
        @Digits(integer = 8 , fraction = 2, message = "Price can have at most 2 decimal places")
        BigDecimal price,

        @NotNull(message = "Currency can't be null")
        @Size(min = 3, max = 3, message = "Currency must be a 3-letter ISO code")
        String currency,

        @NotNull(message = "stock quantity required")
        @PositiveOrZero(message = "Stock quantity cannot be negative")
        int stockQuantity


) { }
