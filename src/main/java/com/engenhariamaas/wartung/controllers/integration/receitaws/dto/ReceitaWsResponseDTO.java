package com.engenhariamaas.wartung.controllers.integration.receitaws.dto;

public record ReceitaWsResponseDTO(
        String fantasyName,
        String legalName,
        String cnpj,
        String phone,
        String email,
        String street,
        String complement,
        String neighborhood,
        String number,
        String zipCode,
        Long cityId
) {
}
