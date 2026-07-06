package com.engenhariamaas.wartung.domain.config.dto.response;

import com.engenhariamaas.wartung.domain.config.Configuration;

public record ConfigurationResponseDTO(String name, String value) {

    public ConfigurationResponseDTO(Configuration config) {
        this(config.getName(), config.getValue());
    }
}

