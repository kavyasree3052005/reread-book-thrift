package com.reread.catalog_service.dtos;


import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record BookResponse(

    Long id,
    String title,
    String author,
    String genre,
    String condition,
    BigDecimal originalPrice,
    BigDecimal price,
    String status,
    OffsetDateTime createdAt

) {}
