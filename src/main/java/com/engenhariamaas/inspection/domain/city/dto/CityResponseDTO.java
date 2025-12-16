package com.engenhariamaas.inspection.domain.city.dto;

import com.engenhariamaas.inspection.domain.city.City;

public record CityResponseDTO(Long id,
                              String nome) {

    public CityResponseDTO(City city) {
        this(city.getId(),
                city.getName());
    }
}

