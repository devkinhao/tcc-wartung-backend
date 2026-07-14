package com.engenhariamaas.wartung.infra.integration.receitaws;

import com.engenhariamaas.wartung.controllers.integration.receitaws.dto.ReceitaWsResponseDTO;
import com.engenhariamaas.wartung.domain.city.City;
import com.engenhariamaas.wartung.domain.city.CityRepository;
import com.engenhariamaas.wartung.infra.integration.receitaws.dto.ReceitaWsApiResponseDTO;
import com.engenhariamaas.wartung.infra.integration.viacep.ViaCepClient;
import com.engenhariamaas.wartung.infra.integration.viacep.dto.ViaCepApiResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReceitaWsServiceTest {

    @Mock
    private ReceitaWsClient receitaWsClient;
    @Mock
    private ViaCepClient viaCepClient;
    @Mock
    private CityRepository cityRepository;

    @InjectMocks
    private ReceitaWsService receitaWsService;

    @Test
    void findByCnpjShouldThrowWhenApiReturnsNull() {
        when(receitaWsClient.findByCnpj("11222333000144")).thenReturn(null);

        assertThatThrownBy(() -> receitaWsService.findByCnpj("11.222.333/0001-44"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("CNPJ not found");
    }

    @Test
    void findByCnpjShouldThrowWithApiMessageWhenStatusIsError() {
        ReceitaWsApiResponseDTO response = new ReceitaWsApiResponseDTO(
                null, null, null, null, null, null, null, null, null, null, null, null,
                "ERROR", "CNPJ inválido"
        );

        when(receitaWsClient.findByCnpj("11222333000144")).thenReturn(response);

        assertThatThrownBy(() -> receitaWsService.findByCnpj("11.222.333/0001-44"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("CNPJ inválido");
    }

    @Test
    void findByCnpjShouldReturnCompanyDataAndResolveCityId() {
        ReceitaWsApiResponseDTO response = new ReceitaWsApiResponseDTO(
                "11.222.333/0001-44", "Legal Name", "Fantasy Name", "(11) 1111-1111", "a@b.com",
                "Street", "123", "Complement", "Neighborhood", "Sao Paulo", "SP", "01310-100",
                "OK", null
        );
        ViaCepApiResponseDTO viaCep = new ViaCepApiResponseDTO(
                "01310-100", "Street", "Complement", "Neighborhood", "Sao Paulo", "SP", "3550308", false
        );
        City city = new City(1L, "Sao Paulo", 3550308, "SP");

        when(receitaWsClient.findByCnpj("11222333000144")).thenReturn(response);
        when(viaCepClient.findByCep("01310100")).thenReturn(viaCep);
        when(cityRepository.findByIbgeCode(3550308)).thenReturn(Optional.of(city));

        ReceitaWsResponseDTO result = receitaWsService.findByCnpj("11.222.333/0001-44");

        assertThat(result.legalName()).isEqualTo("Legal Name");
        assertThat(result.fantasyName()).isEqualTo("Fantasy Name");
        assertThat(result.cityId()).isEqualTo(1L);
    }

    @Test
    void findByCnpjShouldReturnNullCityIdWhenCepIsBlank() {
        ReceitaWsApiResponseDTO response = new ReceitaWsApiResponseDTO(
                "11.222.333/0001-44", "Legal Name", "Fantasy Name", "(11) 1111-1111", "a@b.com",
                "Street", "123", "Complement", "Neighborhood", "Sao Paulo", "SP", "",
                "OK", null
        );

        when(receitaWsClient.findByCnpj("11222333000144")).thenReturn(response);

        ReceitaWsResponseDTO result = receitaWsService.findByCnpj("11.222.333/0001-44");

        assertThat(result.cityId()).isNull();
    }

    @Test
    void findByCnpjShouldReturnNullCityIdWhenCityNotFound() {
        ReceitaWsApiResponseDTO response = new ReceitaWsApiResponseDTO(
                "11.222.333/0001-44", "Legal Name", "Fantasy Name", "(11) 1111-1111", "a@b.com",
                "Street", "123", "Complement", "Neighborhood", "Sao Paulo", "SP", "01310-100",
                "OK", null
        );
        ViaCepApiResponseDTO viaCep = new ViaCepApiResponseDTO(
                "01310-100", "Street", "Complement", "Neighborhood", "Sao Paulo", "SP", "3550308", false
        );

        when(receitaWsClient.findByCnpj("11222333000144")).thenReturn(response);
        when(viaCepClient.findByCep("01310100")).thenReturn(viaCep);
        when(cityRepository.findByIbgeCode(3550308)).thenReturn(Optional.empty());

        ReceitaWsResponseDTO result = receitaWsService.findByCnpj("11.222.333/0001-44");

        assertThat(result.cityId()).isNull();
    }
}
