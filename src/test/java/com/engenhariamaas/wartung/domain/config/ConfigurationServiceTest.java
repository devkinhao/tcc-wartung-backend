package com.engenhariamaas.wartung.domain.config;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfigurationServiceTest {

    @Mock
    private ConfigurationRepository configurationRepository;

    @InjectMocks
    private ConfigurationService configurationService;

    @Test
    void getValueShouldThrowWhenConfigurationNotFound() {
        when(configurationRepository.findByName("MISSING")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> configurationService.getValue("MISSING"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("MISSING");
    }

    @Test
    void getIntValueShouldParseStoredValue() {
        Configuration config = new Configuration();
        config.setName("DIAS_ALERTA_VENCIMENTO");
        config.setValue("30");

        when(configurationRepository.findByName("DIAS_ALERTA_VENCIMENTO")).thenReturn(Optional.of(config));

        assertThat(configurationService.getIntValue("DIAS_ALERTA_VENCIMENTO")).isEqualTo(30);
    }

    @Test
    void updateBatchShouldOnlyUpdateConfigsThatExist() {
        Configuration existing = new Configuration();
        existing.setName("KNOWN");
        existing.setValue("old-value");

        when(configurationRepository.findAllByNameIn(Map.of("KNOWN", "new-value", "UNKNOWN", "ignored").keySet()))
                .thenReturn(List.of(existing));

        configurationService.updateBatch(Map.of("KNOWN", "new-value", "UNKNOWN", "ignored"));

        assertThat(existing.getValue()).isEqualTo("new-value");
    }
}
