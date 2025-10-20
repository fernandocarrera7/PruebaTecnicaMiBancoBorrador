package com.mibanco.quotes.model;
import java.math.*;
import lombok.*;
@Data
@Builder
public class Adjustment{

    private String reason;
    private BigDecimal percent;
    private BigDecimal amount;
}