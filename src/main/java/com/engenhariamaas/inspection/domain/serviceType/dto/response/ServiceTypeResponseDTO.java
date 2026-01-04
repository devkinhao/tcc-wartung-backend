package com.engenhariamaas.inspection.domain.serviceType.dto.response;

import com.engenhariamaas.inspection.domain.serviceType.ServiceType;

public record ServiceTypeResponseDTO(Long id, String name) {

    public ServiceTypeResponseDTO(ServiceType serviceType) {
        this(serviceType.getId(), serviceType.getName());
    }
}
