package com.engenhariamaas.inspection.controllers.integration.cep.dto;

public record CepResponseDTO(
        String street,
        String complement,
        String neighborhood,
        String zipCode,
        Long cityId
) {
}

