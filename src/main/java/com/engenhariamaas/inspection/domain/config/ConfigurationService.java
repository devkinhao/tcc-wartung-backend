package com.engenhariamaas.inspection.domain.config;

import com.engenhariamaas.inspection.domain.config.dto.response.ConfigurationResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConfigurationService {

    private final ConfigurationRepository configurationRepository;

    public String getValue(String name) {
        return configurationRepository.findByName(name)
                .map(Configuration::getValue)
                .orElseThrow(() ->
                        new EntityNotFoundException("Configuration not found: " + name)
                );
    }

    public int getIntValue(String name) {
        return Integer.parseInt(getValue(name));
    }

    public List<ConfigurationResponseDTO> findAll() {
        return configurationRepository.findAllByOrderByNameAsc().stream()
                .map(ConfigurationResponseDTO::new)
                .toList();
    }

    /*
    public void update(String name, String value) {
        Configuration config = configurationRepository.findByName(name)
                .orElseThrow(() ->
                        new EntityNotFoundException("Configuration not found: " + name)
                );

        config.setValue(value);
    }
    */

    @Transactional
    public void updateBatch(Map<String, String> values) {

        List<Configuration> configs = configurationRepository.findAllByNameIn(values.keySet());

        for (Configuration config : configs) {
            config.setValue(values.get(config.getName()));
        }
    }

}

