package com.engenhariamaas.wartung.domain.serviceType.dto.response;

import com.engenhariamaas.wartung.domain.serviceType.ServiceType;

public record ServiceTypeResponseDTO(Long id, String name) {

    public ServiceTypeResponseDTO(ServiceType serviceType) {
        this(serviceType.getId(), serviceType.getName());
    }
}
