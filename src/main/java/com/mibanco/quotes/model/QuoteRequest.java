package com.mibanco.quotes.model;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class QuoteRequest{
    @NotBlank
    private String brand;
    @NotBlank private String model;
    @NotNull @Min(1980)
    private Integer year;
    @NotNull private Usage usage;
    @NotNull @Min(18)
    private Integer driverAge;
}