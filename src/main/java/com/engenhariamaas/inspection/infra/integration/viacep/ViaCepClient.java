package com.engenhariamaas.inspection.infra.integration.viacep;

import com.engenhariamaas.inspection.infra.integration.viacep.dto.ViaCepApiResponseDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ViaCepClient {

    private final RestClient restClient;

    public ViaCepClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("https://viacep.com.br/ws").build();
    }

    public ViaCepApiResponseDTO findByCep(String cep) {
        return restClient.get().uri("/{cep}/json", cep).retrieve().body(ViaCepApiResponseDTO.class);
    }
}

