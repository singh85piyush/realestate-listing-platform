package com.habulus.realestate.dto;

import com.habulus.realestate.entity.ListingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ListingResponse(Long id,
                              String title,
                              String description,
                              Long cityId,
                              String city,
                              Long agentId,
                              String agentName,
                              BigDecimal askingPrice,
                              ListingStatus status,
                              List<String> amenities,
                              Long version,
                              LocalDateTime createdAt) {
}
