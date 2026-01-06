package com.engenhariamaas.inspection.infra.integration.viacep;

import com.engenhariamaas.inspection.controllers.integration.viacep.dto.ViaCepResponseDTO;
import com.engenhariamaas.inspection.domain.city.City;
import com.engenhariamaas.inspection.domain.city.CityRepository;
import com.engenhariamaas.inspection.infra.integration.viacep.dto.ViaCepApiResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ViaCepService {

    private final ViaCepClient viaCepClient;
    private final CityRepository cityRepository;

    public ViaCepResponseDTO findAddressByCep(String cep) {

        ViaCepApiResponseDTO viaCep = viaCepClient.findByCep(cep);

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

        return new ViaCepResponseDTO(viaCep.street(), viaCep.complement(), viaCep.neighborhood(), viaCep.cep(), city.getId());
    }
}

