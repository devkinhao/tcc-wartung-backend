package com.engenhariamaas.wartung.infra.integration.viacep;

import com.engenhariamaas.wartung.controllers.integration.viacep.dto.ViaCepResponseDTO;
import com.engenhariamaas.wartung.domain.city.City;
import com.engenhariamaas.wartung.domain.city.CityRepository;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.infra.integration.viacep.dto.ViaCepApiResponseDTO;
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
                .orElseThrow(() -> new BusinessException(
                        "The ZIP code belongs to a city that is not registered (IBGE code " + ibgeCode + ")",
                        "CEP_CITY_NOT_REGISTERED"));

        return new ViaCepResponseDTO(viaCep.street(), viaCep.complement(), viaCep.neighborhood(), viaCep.cep(), city.getId());
    }

    /** Versão "melhor esforço" para integrações onde a cidade é opcional: retorna {@code null} em vez de lançar. */
    public Long resolveCityIdByCep(String cep) {
        ViaCepApiResponseDTO viaCep = viaCepClient.findByCep(cep);

        if (viaCep == null || viaCep.erro() || viaCep.ibgeCode() == null) {
            return null;
        }

        return cityRepository.findByIbgeCode(Integer.parseInt(viaCep.ibgeCode()))
                .map(City::getId)
                .orElse(null);
    }
}

