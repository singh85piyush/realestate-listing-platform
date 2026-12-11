package com.habulus.realestate.repository;

import com.habulus.realestate.entity.Listing;
import com.habulus.realestate.entity.ListingStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
public interface ListingRepository extends
        JpaRepository<Listing, Long>,
        JpaSpecificationExecutor<Listing> {

    List<Listing> findByAgentId(Long agentId);

    List<Listing> findByStatus(ListingStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM Listing l WHERE l.id = :id")
    Optional<Listing> findByIdForUpdate(
            @Param("id") Long id);

}
