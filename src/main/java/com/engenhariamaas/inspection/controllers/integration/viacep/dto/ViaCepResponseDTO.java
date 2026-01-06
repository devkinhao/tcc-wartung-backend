package com.engenhariamaas.inspection.controllers.integration.viacep.dto;

public record ViaCepResponseDTO(
        String street,
        String complement,
        String neighborhood,
        String zipCode,
        Long cityId
) {
}

