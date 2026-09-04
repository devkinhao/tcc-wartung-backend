package com.engenhariamaas.wartung.domain.serviceType.dto.response;

import com.engenhariamaas.wartung.domain.serviceType.ServiceType;
import com.engenhariamaas.wartung.domain.serviceType.enums.ServiceCategory;

public record ServiceTypeResponseDTO(Long id, String name, ServiceCategory category) {

    public ServiceTypeResponseDTO(ServiceType serviceType) {
        this(serviceType.getId(), serviceType.getName(), serviceType.getCategory());
    }
}
