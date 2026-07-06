package com.engenhariamaas.wartung.controllers.integration.viacep.dto;

public record ViaCepResponseDTO(
        String street,
        String complement,
        String neighborhood,
        String zipCode,
        Long cityId
) {
}

