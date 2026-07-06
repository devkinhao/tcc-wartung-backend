package com.engenhariamaas.wartung.domain.city.dto.response;

import com.engenhariamaas.wartung.domain.city.City;

public record CityResponseDTO(Long id,
                              String name) {

    public CityResponseDTO(City city) {
        this(city.getId(), city.getName());
    }
}

