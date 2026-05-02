package com.engenhariamaas.inspection.domain.dashboard.dto;

/** Quantidade de clientes ativos em cada cidade, em ordem decrescente. */
public record CustomersByCityItemResponseDTO(
        String city,
        long count
) {
    public CustomersByCityItemResponseDTO(CustomersByCityProjection p) {
        this(p.getCity(), p.getCount());
    }
}
