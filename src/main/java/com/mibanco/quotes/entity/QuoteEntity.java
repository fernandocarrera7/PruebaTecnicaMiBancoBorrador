package com.mibanco.quotes.entity;

import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import lombok.*;

@Table(name = "quotes", schema = "dbo")
@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class QuoteEntity {

    @Id
    private UUID id;

    private String brand;
    private String model;

    @Column("year")
    private Integer year;

    @Column("usage_val")
    private String usage;

    @Column("driver_age")
    private Integer driverAge;

    @Column("base_price")
    private BigDecimal basePrice;

    private BigDecimal total;

    @Column("adj_year")  private BigDecimal adjYear;
    @Column("adj_usage") private BigDecimal adjUsage;
    @Column("adj_age")   private BigDecimal adjAge;
    @Column("adj_brand") private BigDecimal adjBrand;

    @Column("created_at")
    private LocalDateTime createdAt;
}