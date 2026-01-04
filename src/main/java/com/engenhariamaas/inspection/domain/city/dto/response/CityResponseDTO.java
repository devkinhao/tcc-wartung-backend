package com.engenhariamaas.inspection.domain.city.dto.response;

import com.engenhariamaas.inspection.domain.city.City;

public record CityResponseDTO(Long id,
                              String name) {

    public CityResponseDTO(City city) {
        this(city.getId(), city.getName());
    }
}

