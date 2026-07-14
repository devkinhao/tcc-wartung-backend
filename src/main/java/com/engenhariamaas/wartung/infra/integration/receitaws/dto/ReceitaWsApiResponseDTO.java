package com.engenhariamaas.wartung.infra.integration.receitaws.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReceitaWsApiResponseDTO(

        String cnpj,

        @JsonProperty("nome")
        String legalName,

        @JsonProperty("fantasia")
        String fantasyName,

        @JsonProperty("telefone")
        String phone,

        String email,

        @JsonProperty("logradouro")
        String street,

        @JsonProperty("numero")
        String number,

        @JsonProperty("complemento")
        String complement,

        @JsonProperty("bairro")
        String neighborhood,

        @JsonProperty("municipio")
        String city,

        String uf,

        String cep,

        String status,

        String message
) {
}
