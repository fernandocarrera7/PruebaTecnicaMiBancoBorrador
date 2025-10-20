package com.mibanco.quotes.model;
import java.math.*;
import java.time.*;
import java.util.*;
import lombok.*;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuoteResponse{
    private UUID id;
    private BigDecimal base;
    private java.util.List<Adjustment> adjustments;
    private BigDecimal total;
    private Instant createdAt;
}