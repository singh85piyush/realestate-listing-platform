package com.habulus.realestate.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
public record ListingUpdateRequest( @NotNull
                                    @PositiveOrZero
                                    Long version,

                                    @NotNull
                                    @Valid
                                    ListingRequest listing) {
}
