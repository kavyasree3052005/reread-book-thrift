package com.reread.catalog_service.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookRequest(

    @NotBlank(message = "Title is required")
    String title,

    @NotBlank(message = "Author is required")
    String author,

    String genre,

    @NotBlank(message = "Book condition is required")
    String condition,

    @DecimalMin(value = "0.0", inclusive = false,
            message = "Original price must be positive")
    BigDecimal originalPrice,

    @NotNull(message = "Selling price is required")
    @DecimalMin(value = "0.0", inclusive = false,
            message = "Selling price must be positive")
    BigDecimal price

) {}
