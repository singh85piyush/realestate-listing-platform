package com.habulus.realestate.controller;

import com.habulus.realestate.dto.ListingRequest;
import com.habulus.realestate.dto.ListingResponse;
import com.habulus.realestate.dto.ListingUpdateRequest;
import com.habulus.realestate.dto.PageResponse;
import com.habulus.realestate.entity.ListingStatus;
import com.habulus.realestate.service.ListingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/listings")
public class ListingController {
    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @GetMapping
    public PageResponse<ListingResponse> getListings(

            @RequestParam(required = false)
            String city,

            @RequestParam(required = false)
            BigDecimal minPrice,

            @RequestParam(required = false)
            BigDecimal maxPrice,

            @RequestParam(required = false)
            Long amenityId,

            @RequestParam(required = false)
            ListingStatus status,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size) {

        return listingService.getListings(
                city,
                minPrice,
                maxPrice,
                amenityId,
                status,
                page,
                size
        );
    }

    @GetMapping("/{id}")
    public ListingResponse getListingById(
            @PathVariable Long id) {

        return listingService.getListingById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListingResponse createListing(
            @Valid @RequestBody ListingRequest request,
            Authentication authentication) {

        return listingService.createListing(
                request,
                authentication.getName());
    }

    @PutMapping("/{id}")
    public ListingResponse updateListing(
            @PathVariable Long id,
            @Valid @RequestBody ListingUpdateRequest request,
            Authentication authentication) {

        return listingService.updateListing(
                id,
                request,
                authentication.getName());
    }
}
