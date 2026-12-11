package com.habulus.realestate.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Set;

public record ListingRequest( @NotBlank(message = "Title is required")
                              @Size(max = 200)
                              String title,

                              @Size(max = 5000)
                              String description,

                              @NotNull(message = "City is required")
                              @Positive
                              Long cityId,

                              @NotNull(message = "Asking price is required")
                              @DecimalMin(value = "0.01")
                              @Digits(integer = 13, fraction = 2)
                              BigDecimal askingPrice,

                              @NotNull
                              Set<@NotNull @Positive Long> amenityIds) {
}
