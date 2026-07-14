package com.engenhariamaas.wartung.infra.integration.receitaws;

import com.engenhariamaas.wartung.infra.integration.receitaws.dto.ReceitaWsApiResponseDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ReceitaWsClient {

    private final RestClient restClient;

    public ReceitaWsClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("https://www.receitaws.com.br/v1").build();
    }

    public ReceitaWsApiResponseDTO findByCnpj(String cnpj) {
        return restClient.get().uri("/cnpj/{cnpj}", cnpj).retrieve().body(ReceitaWsApiResponseDTO.class);
    }
}
