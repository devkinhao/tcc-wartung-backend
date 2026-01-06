package com.engenhariamaas.inspection.infra.integration.viacep.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ViaCepApiResponseDTO(

        String cep,

        @JsonProperty("logradouro")
        String street,

        @JsonProperty("complemento")
        String complement,

        @JsonProperty("bairro")
        String neighborhood,

        @JsonProperty("localidade")
        String city,

        @JsonProperty("uf")
        String state,

        @JsonProperty("ibge")
        String ibgeCode,

        boolean erro
) {
}

