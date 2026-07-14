package com.engenhariamaas.wartung.domain.serviceType.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ServiceTypeUpdateRequestDTO(@NotBlank @Size(max = 30) String name) {
}
