package com.habulus.realestate.service;

import com.habulus.realestate.dto.ListingResponse;
import com.habulus.realestate.dto.PageResponse;
import com.habulus.realestate.entity.Amenity;
import com.habulus.realestate.entity.Listing;
import com.habulus.realestate.entity.ListingStatus;
import com.habulus.realestate.repository.ListingRepository;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.habulus.realestate.dto.ListingRequest;
import com.habulus.realestate.dto.ListingUpdateRequest;
import com.habulus.realestate.entity.City;
import com.habulus.realestate.entity.User;
import com.habulus.realestate.entity.Role;
import com.habulus.realestate.repository.CityRepository;
import com.habulus.realestate.repository.UserRepository;
import com.habulus.realestate.repository.AmenityRepository;

import org.springframework.dao.OptimisticLockingFailureException;

import java.util.HashSet;
import java.util.Objects;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
@Service
@Transactional(readOnly = true)
public class ListingService {
    private final ListingRepository listingRepository;
    private final CityRepository cityRepository;
    private final UserRepository userRepository;
    private final AmenityRepository amenityRepository;

    public ListingService(
            ListingRepository listingRepository,
            CityRepository cityRepository,
            UserRepository userRepository,
            AmenityRepository amenityRepository) {

        this.listingRepository = listingRepository;
        this.cityRepository = cityRepository;
        this.userRepository = userRepository;
        this.amenityRepository = amenityRepository;
    }
    @Transactional
    public ListingResponse createListing(
            ListingRequest request, String email) {

        User agent = getAgent(email);

        Listing listing = new Listing();

        listing.setAgent(agent);
        listing.setStatus(ListingStatus.ACTIVE);

        applyListingDetails(listing, request);

        return mapToResponse(
                listingRepository.saveAndFlush(listing));
    }

    @Transactional
    public ListingResponse updateListing(
            Long id,
            ListingUpdateRequest request,
            String email) {

        User agent = getAgent(email);

        Listing listing = listingRepository.findById(id)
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

        if (!Objects.equals(
                listing.getVersion(),
                request.version())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Listing version is outdated");
        }

        if (listing.getStatus() == ListingStatus.SOLD) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Sold listings cannot be updated");
        }

        applyListingDetails(listing, request.listing());

        try {

            return mapToResponse(
                    listingRepository.saveAndFlush(listing));

        } catch (OptimisticLockingFailureException ex) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Listing was updated by another request");
        }
    }

    private User getAgent(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));

        if (user.getRole() != Role.AGENT) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only agents can manage listings");
        }

        return user;
    }

    private void applyListingDetails(
            Listing listing, ListingRequest request) {

        City city = cityRepository
                .findById(request.cityId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Invalid city ID"));

        List<Amenity> amenities =
                amenityRepository.findAllById(
                        request.amenityIds());

        if (amenities.size()
                != request.amenityIds().size()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid amenity IDs");
        }

        listing.setTitle(request.title().trim());
        listing.setDescription(request.description());
        listing.setCity(city);
        listing.setAskingPrice(request.askingPrice());
        listing.setAmenities(new HashSet<>(amenities));
    }

    public PageResponse<ListingResponse> getListings(
            String city,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long amenityId,
            ListingStatus status,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }
        if ((minPrice != null && minPrice.signum() < 0)
                || (maxPrice != null && maxPrice.signum() < 0)
                || (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid price range");
        }

        Specification<Listing> specification =
                (root, query, cb) -> {

                    List<Predicate> predicates = new ArrayList<>();

                    if (city != null && !city.isBlank()){
                        predicates.add(
                                cb.equal(
                                        cb.lower(root.get("city").get("name")),
                                        city.trim().toLowerCase(java.util.Locale.ROOT)
                                )
                        );
                    }

                    if (minPrice != null) {
                        predicates.add(
                                cb.greaterThanOrEqualTo(
                                        root.<BigDecimal>get("askingPrice"),
                                        minPrice
                                )
                        );
                    }

                    if (maxPrice != null) {
                        predicates.add(
                                cb.lessThanOrEqualTo(
                                        root.<BigDecimal>get("askingPrice"),
                                        maxPrice
                                )
                        );
                    }

                    if (amenityId != null) {
                        predicates.add(
                                cb.equal(
                                        root.join("amenities").get("id"),
                                        amenityId
                                )
                        );

                        query.distinct(true);
                    }

                    if (status != null) {
                        predicates.add(
                                cb.equal(root.get("status"), status)
                        );
                    }

                    return cb.and(
                            predicates.toArray(new Predicate[0])
                    );
                };

        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        Page<ListingResponse> result = listingRepository
                .findAll(specification, pageable)
                .map(this::mapToResponse);

        return new PageResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    public ListingResponse getListingById(Long id) {

        Listing listing = listingRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Listing not found with ID: " + id
                        )
                );

        return mapToResponse(listing);
    }

    private ListingResponse mapToResponse(Listing listing) {

        List<String> amenities = listing.getAmenities()
                .stream()
                .map(Amenity::getName)
                .sorted()
                .toList();

        return new ListingResponse(
                listing.getId(),
                listing.getTitle(),
                listing.getDescription(),
                listing.getCity().getId(),
                listing.getCity().getName(),
                listing.getAgent().getId(),
                listing.getAgent().getName(),
                listing.getAskingPrice(),
                listing.getStatus(),
                amenities,
                listing.getVersion(),
                listing.getCreatedAt()
        );
    }
}
