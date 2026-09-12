package com.engenhariamaas.wartung.infra.integration.receitaws;

import com.engenhariamaas.wartung.controllers.integration.receitaws.dto.ReceitaWsResponseDTO;
import com.engenhariamaas.wartung.infra.integration.receitaws.dto.ReceitaWsApiResponseDTO;
import com.engenhariamaas.wartung.infra.integration.viacep.ViaCepService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReceitaWsService {

    private final ReceitaWsClient receitaWsClient;
    private final ViaCepService viaCepService;

    public ReceitaWsResponseDTO findByCnpj(String cnpj) {

        String digitsOnlyCnpj = cnpj.replaceAll("\\D", "");

        ReceitaWsApiResponseDTO receita = receitaWsClient.findByCnpj(digitsOnlyCnpj);

        if (receita == null || "ERROR".equalsIgnoreCase(receita.status())) {
            String message = (receita != null && receita.message() != null) ? receita.message() : "CNPJ not found";
            throw new EntityNotFoundException(message);
        }

        return new ReceitaWsResponseDTO(
                receita.fantasyName(),
                receita.legalName(),
                receita.cnpj(),
                receita.phone(),
                receita.email(),
                receita.street(),
                receita.complement(),
                receita.neighborhood(),
                receita.number(),
                receita.cep(),
                resolveCityId(receita.cep())
        );
    }

    /* Address/city enrichment is best-effort: a failure here shouldn't block filling in
       the company data, since the user can still pick the city manually. */
    private Long resolveCityId(String cep) {
        if (cep == null || cep.isBlank()) {
            return null;
        }

        try {
            String digitsOnlyCep = cep.replaceAll("\\D", "");
            return viaCepService.resolveCityIdByCep(digitsOnlyCep);
        } catch (Exception e) {
            log.warn("Could not resolve city for CEP {} returned by ReceitaWS", cep, e);
            return null;
        }
    }
}
