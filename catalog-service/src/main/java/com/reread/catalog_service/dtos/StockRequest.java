package com.reread.catalog_service.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockRequest(

    @NotNull(message = "Order ID is required")
    @Positive(message = "Order ID must be positive")
    Long orderId

) {}
