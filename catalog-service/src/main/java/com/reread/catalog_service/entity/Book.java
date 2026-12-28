package com.reread.catalog_service.entity;


import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "book")
@Getter @Setter @NoArgsConstructor
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String author;
    private String genre;

    @Column(name = "book_condition")
    private String condition;

    private BigDecimal originalPrice;
    private BigDecimal price;
    private String status = "AVAILABLE";
    private Long reservedByOrder;
    private OffsetDateTime reservedUntil;

    @Column(insertable = false, updatable = false)
    private OffsetDateTime createdAt;
}