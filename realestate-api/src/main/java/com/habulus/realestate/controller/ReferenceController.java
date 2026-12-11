package com.habulus.realestate.controller;


import com.habulus.realestate.repository.CityRepository;
import com.habulus.realestate.repository.AmenityRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reference")
public class ReferenceController {
    private final CityRepository cityRepository;
    private final AmenityRepository amenityRepository;

    public ReferenceController(
            CityRepository cityRepository,
            AmenityRepository amenityRepository) {

        this.cityRepository = cityRepository;
        this.amenityRepository = amenityRepository;
    }

    public record Option(Long id, String name) {}

    public record ReferenceData(
            List<Option> cities,
            List<Option> amenities) {}

    @GetMapping
    public ReferenceData getReferenceData() {

        var cities = cityRepository.findAll()
                .stream()
                .map(city -> new Option(
                        city.getId(),
                        city.getName()))
                .toList();

        var amenities = amenityRepository.findAll()
                .stream()
                .map(amenity -> new Option(
                        amenity.getId(),
                        amenity.getName()))
                .toList();

        return new ReferenceData(cities, amenities);
    }
}
