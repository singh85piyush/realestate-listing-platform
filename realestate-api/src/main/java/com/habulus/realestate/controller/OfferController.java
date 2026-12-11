package com.habulus.realestate.controller;

import com.habulus.realestate.dto.OfferRequest;
import com.habulus.realestate.dto.OfferResponse;
import com.habulus.realestate.service.OfferService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
public class OfferController {
    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OfferResponse createOffer(
            @Valid @RequestBody OfferRequest request,
            Authentication authentication) {

        return offerService.createOffer(
                request,
                authentication.getName());
    }

    @GetMapping("/mine")
    public List<OfferResponse> getMyOffers(
            Authentication authentication) {

        return offerService.getMyOffers(
                authentication.getName());
    }

    @PatchMapping("/{listingId}/{offerId}/accept")
    public OfferResponse acceptOffer(
            @PathVariable Long listingId,
            @PathVariable Long offerId,
            Authentication authentication) {

        return offerService.decideOffer(
                listingId,
                offerId,
                true,
                authentication.getName());
    }

    @PatchMapping("/{listingId}/{offerId}/reject")
    public OfferResponse rejectOffer(
            @PathVariable Long listingId,
            @PathVariable Long offerId,
            Authentication authentication) {

        return offerService.decideOffer(
                listingId,
                offerId,
                false,
                authentication.getName());
    }
}
