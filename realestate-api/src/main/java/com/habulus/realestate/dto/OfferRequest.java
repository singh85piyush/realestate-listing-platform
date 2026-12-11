package com.habulus.realestate.dto;


import jakarta.validation.constraints.*;

import java.math.BigDecimal;
public record OfferRequest(  @NotNull
                             @Positive
                             Long listingId,

                             @NotNull
                             @DecimalMin("0.01")
                             @Digits(integer = 13, fraction = 2)
                             BigDecimal offerAmount) {
}
