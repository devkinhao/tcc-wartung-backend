package com.engenhariamaas.wartung.infra.integration.viacep;

import com.engenhariamaas.wartung.controllers.integration.viacep.dto.ViaCepResponseDTO;
import com.engenhariamaas.wartung.domain.city.City;
import com.engenhariamaas.wartung.domain.city.CityRepository;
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
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "City not found for IBGE code " + ibgeCode
                        )
                );

        return new ViaCepResponseDTO(viaCep.street(), viaCep.complement(), viaCep.neighborhood(), viaCep.cep(), city.getId());
    }

    /**
     * Resolve o id da cidade a partir de um CEP (já sem máscara), sem lançar exceção —
     * usado por integrações "melhor esforço" (ex: ReceitaWsService) onde a cidade é só
     * um enriquecimento opcional. Retorna {@code null} se o CEP for inválido/não encontrado.
     */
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

