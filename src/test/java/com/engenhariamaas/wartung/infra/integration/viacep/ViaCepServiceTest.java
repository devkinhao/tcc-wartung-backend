package com.engenhariamaas.wartung.infra.integration.viacep;

import com.engenhariamaas.wartung.controllers.integration.viacep.dto.ViaCepResponseDTO;
import com.engenhariamaas.wartung.domain.city.City;
import com.engenhariamaas.wartung.domain.city.CityRepository;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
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
class ViaCepServiceTest {

    @Mock
    private ViaCepClient viaCepClient;
    @Mock
    private CityRepository cityRepository;

    @InjectMocks
    private ViaCepService viaCepService;

    @Test
    void findAddressByCepShouldThrowWhenCepNotFound() {
        when(viaCepClient.findByCep("00000000")).thenReturn(null);

        assertThatThrownBy(() -> viaCepService.findAddressByCep("00000000"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("CEP not found");
    }

    @Test
    void findAddressByCepShouldRejectACepOfACityThatIsNotRegistered() {
        ViaCepApiResponseDTO viaCep = new ViaCepApiResponseDTO(
                "88801-000", "Street", "Complement", "Neighborhood", "Criciuma", "SC", "4204608", false
        );

        when(viaCepClient.findByCep("88801000")).thenReturn(viaCep);
        when(cityRepository.findByIbgeCode(4204608)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> viaCepService.findAddressByCep("88801000"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not registered");
    }

    @Test
    void findAddressByCepShouldReturnAddressWithCityId() {
        ViaCepApiResponseDTO viaCep = new ViaCepApiResponseDTO(
                "01310-100", "Street", "Complement", "Neighborhood", "Sao Paulo", "SP", "3550308", false
        );
        City city = new City(1L, "Sao Paulo", 3550308, "SP");

        when(viaCepClient.findByCep("01310100")).thenReturn(viaCep);
        when(cityRepository.findByIbgeCode(3550308)).thenReturn(Optional.of(city));

        ViaCepResponseDTO result = viaCepService.findAddressByCep("01310100");

        assertThat(result.cityId()).isEqualTo(1L);
    }

    @Test
    void resolveCityIdByCepShouldReturnNullWhenCepErrors() {
        when(viaCepClient.findByCep("00000000")).thenReturn(null);

        assertThat(viaCepService.resolveCityIdByCep("00000000")).isNull();
    }

    @Test
    void resolveCityIdByCepShouldReturnNullWhenCityNotFound() {
        ViaCepApiResponseDTO viaCep = new ViaCepApiResponseDTO(
                "01310-100", "Street", "Complement", "Neighborhood", "Sao Paulo", "SP", "3550308", false
        );

        when(viaCepClient.findByCep("01310100")).thenReturn(viaCep);
        when(cityRepository.findByIbgeCode(3550308)).thenReturn(Optional.empty());

        assertThat(viaCepService.resolveCityIdByCep("01310100")).isNull();
    }

    @Test
    void resolveCityIdByCepShouldReturnCityIdWhenFound() {
        ViaCepApiResponseDTO viaCep = new ViaCepApiResponseDTO(
                "01310-100", "Street", "Complement", "Neighborhood", "Sao Paulo", "SP", "3550308", false
        );
        City city = new City(1L, "Sao Paulo", 3550308, "SP");

        when(viaCepClient.findByCep("01310100")).thenReturn(viaCep);
        when(cityRepository.findByIbgeCode(3550308)).thenReturn(Optional.of(city));

        assertThat(viaCepService.resolveCityIdByCep("01310100")).isEqualTo(1L);
    }
}
