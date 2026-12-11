package com.habulus.realestate.repository;

import com.habulus.realestate.entity.Offer;
import com.habulus.realestate.entity.OfferStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
public interface OfferRepository extends  JpaRepository<Offer, Long> {

    List<Offer> findByListingId(Long listingId);

    List<Offer> findByBuyerId(Long buyerId);

    List<Offer> findByListingIdAndStatus(
            Long listingId, OfferStatus status);

    List<Offer> findByListingAgentId(Long agentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT o FROM Offer o
        WHERE o.listing.id = :listingId
        """)
    List<Offer> findByListingIdForUpdate(
            @Param("listingId") Long listingId);

}
