package com.engenhariamaas.wartung.infra.integration.abvtex;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AbvtexListClient {

    private static final String LIST_URL = "https://abvtex.techsocial.com.br/storage/lista-empresas.pdf";

    private final RestClient restClient;

    public AbvtexListClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    /** Baixa o PDF com a lista atual de empresas da ABVTEX. */
    public byte[] download() {
        return restClient.get().uri(LIST_URL).retrieve().body(byte[].class);
    }
}
