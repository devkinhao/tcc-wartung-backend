package com.engenhariamaas.wartung.infra.integration.receitaws;

import com.engenhariamaas.wartung.controllers.integration.receitaws.dto.ReceitaWsResponseDTO;
import com.engenhariamaas.wartung.infra.integration.receitaws.dto.ReceitaWsApiResponseDTO;
import com.engenhariamaas.wartung.infra.integration.viacep.ViaCepService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReceitaWsServiceTest {

    @Mock
    private ReceitaWsClient receitaWsClient;
    @Mock
    private ViaCepService viaCepService;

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

        when(receitaWsClient.findByCnpj("11222333000144")).thenReturn(response);
        when(viaCepService.resolveCityIdByCep("01310100")).thenReturn(1L);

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

        when(receitaWsClient.findByCnpj("11222333000144")).thenReturn(response);
        when(viaCepService.resolveCityIdByCep("01310100")).thenReturn(null);

        ReceitaWsResponseDTO result = receitaWsService.findByCnpj("11.222.333/0001-44");

        assertThat(result.cityId()).isNull();
    }
}
