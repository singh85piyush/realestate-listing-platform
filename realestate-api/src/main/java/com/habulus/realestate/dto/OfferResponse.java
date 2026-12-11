package com.habulus.realestate.dto;


import com.habulus.realestate.entity.OfferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
public record OfferResponse( Long id,
                             Long listingId,
                             String listingTitle,
                             Long buyerId,
                             String buyerName,
                             BigDecimal offerAmount,
                             OfferStatus status,
                             LocalDateTime createdAt) {
}
