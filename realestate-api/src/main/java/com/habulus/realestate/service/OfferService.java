package com.habulus.realestate.service;


import com.habulus.realestate.dto.OfferRequest;
import com.habulus.realestate.dto.OfferResponse;
import com.habulus.realestate.entity.*;
import com.habulus.realestate.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class OfferService {
    private final OfferRepository offerRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    public OfferService(
            OfferRepository offerRepository,
            ListingRepository listingRepository,
            UserRepository userRepository) {

        this.offerRepository = offerRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OfferResponse createOffer(
            OfferRequest request, String email) {

        User buyer = getUser(email, Role.BUYER);

        Listing listing = listingRepository
                .findByIdForUpdate(request.listingId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Listing not found"));

        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Listing is not available");
        }

        List<Offer> existingOffers =
                offerRepository.findByListingIdForUpdate(
                        listing.getId());

        boolean alreadyPending = existingOffers.stream()
                .anyMatch(offer ->
                        Objects.equals(
                                offer.getBuyer().getId(),
                                buyer.getId())
                                && offer.getStatus() == OfferStatus.PENDING);

        if (alreadyPending) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already have a pending offer");
        }

        Offer offer = new Offer();

        offer.setListing(listing);
        offer.setBuyer(buyer);
        offer.setOfferAmount(request.offerAmount());
        offer.setStatus(OfferStatus.PENDING);

        return mapToResponse(
                offerRepository.saveAndFlush(offer));
    }

    public List<OfferResponse> getMyOffers(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));

        List<Offer> offers;

        if (user.getRole() == Role.BUYER) {

            offers = offerRepository.findByBuyerId(
                    user.getId());

        } else {

            offers = offerRepository.findByListingAgentId(
                    user.getId());
        }

        return offers.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public OfferResponse decideOffer(
            Long listingId,
            Long offerId,
            boolean accept,
            String email) {

        User agent = getUser(email, Role.AGENT);

        Listing listing = listingRepository
                .findByIdForUpdate(listingId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Listing not found"));

        if (!Objects.equals(
                listing.getAgent().getId(),
                agent.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not own this listing");
        }

        List<Offer> offers =
                offerRepository.findByListingIdForUpdate(
                        listingId);

        Offer selectedOffer = offers.stream()
                .filter(offer ->
                        Objects.equals(offer.getId(), offerId))
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Offer not found"));

        if (selectedOffer.getStatus()
                != OfferStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Offer has already been processed");
        }

        if (accept) {

            if (listing.getStatus()
                    != ListingStatus.ACTIVE) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Listing is no longer available");
            }

            selectedOffer.setStatus(
                    OfferStatus.ACCEPTED);

            listing.setStatus(ListingStatus.SOLD);

            for (Offer otherOffer : offers) {

                if (!Objects.equals(
                        otherOffer.getId(), offerId)
                        && otherOffer.getStatus()
                        == OfferStatus.PENDING) {

                    otherOffer.setStatus(
                            OfferStatus.REJECTED);
                }
            }

            listingRepository.save(listing);

            offerRepository.saveAll(offers);

        } else {

            selectedOffer.setStatus(
                    OfferStatus.REJECTED);

            offerRepository.save(selectedOffer);
        }

        offerRepository.flush();

        return mapToResponse(selectedOffer);
    }

    private User getUser(String email, Role requiredRole) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));

        if (user.getRole() != requiredRole) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Operation not allowed for your role");
        }

        return user;
    }

    private OfferResponse mapToResponse(Offer offer) {

        return new OfferResponse(
                offer.getId(),
                offer.getListing().getId(),
                offer.getListing().getTitle(),
                offer.getBuyer().getId(),
                offer.getBuyer().getName(),
                offer.getOfferAmount(),
                offer.getStatus(),
                offer.getCreatedAt()
        );
    }
}
