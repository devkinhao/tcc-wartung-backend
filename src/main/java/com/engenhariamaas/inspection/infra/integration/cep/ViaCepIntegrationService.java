package com.engenhariamaas.inspection.infra.integration.cep;

import com.engenhariamaas.inspection.controllers.integration.cep.dto.CepResponseDTO;
import com.engenhariamaas.inspection.domain.city.City;
import com.engenhariamaas.inspection.domain.city.CityRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ViaCepIntegrationService {

    private final ViaCepClient viaCepClient;
    private final CityRepository cityRepository;

    public CepResponseDTO findAddressByCep(String cep) {

        ViaCepResponseDTO viaCep = viaCepClient.findByCep(cep);

        if (viaCep == null || viaCep.erro()) {
            throw new EntityNotFoundException("CEP not found");
        }

        int ibgeCode = Integer.parseInt(viaCep.ibgeCode());

        City city = cityRepository.findByIbgeCode(ibgeCode)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "City not found for IBGE code " + ibgeCode
                        )
                );

        return new CepResponseDTO(viaCep.street(), viaCep.complement(), viaCep.neighborhood(), viaCep.cep(), city.getId());
    }
}

