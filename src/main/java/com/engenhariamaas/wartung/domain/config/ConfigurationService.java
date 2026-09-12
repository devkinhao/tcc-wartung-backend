package com.engenhariamaas.wartung.domain.config;

import com.engenhariamaas.wartung.domain.config.dto.request.EmailSettingsUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.config.dto.response.ConfigurationResponseDTO;
import com.engenhariamaas.wartung.domain.config.dto.response.EmailSettingsResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    public boolean getBooleanValue(String name) {
        return Boolean.parseBoolean(getValue(name));
    }

    // As chaves de e-mail têm seu próprio endpoint admin-only (/configurations/email)
    // e nunca devem aparecer no GET/PUT genérico, que é aberto a qualquer usuário
    // autenticado.
    public List<ConfigurationResponseDTO> findAll() {
        return configurationRepository.findAllByOrderByNameAsc().stream()
                .filter(config -> !ConfigNames.EMAIL_CONFIG_NAMES.contains(config.getName()))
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

        List<Configuration> configs = configurationRepository.findAllByNameIn(values.keySet()).stream()
                .filter(config -> !ConfigNames.EMAIL_CONFIG_NAMES.contains(config.getName()))
                .toList();

        for (Configuration config : configs) {
            config.setValue(values.get(config.getName()));
        }
    }

    public EmailSettingsResponseDTO getEmailSettings() {
        Map<String, String> values = configurationRepository.findAllByNameIn(ConfigNames.EMAIL_CONFIG_NAMES).stream()
                .collect(Collectors.toMap(Configuration::getName, Configuration::getValue));

        String password = values.get(ConfigNames.MAIL_PASSWORD);

        return new EmailSettingsResponseDTO(
                values.get(ConfigNames.MAIL_HOST),
                Integer.parseInt(values.get(ConfigNames.MAIL_PORT)),
                values.get(ConfigNames.MAIL_USERNAME),
                values.get(ConfigNames.MAIL_FROM),
                password != null && !password.isBlank(),
                Boolean.parseBoolean(values.get(ConfigNames.MAIL_SEND_COPY_TO_SENDER))
        );
    }

    @Transactional
    public void updateEmailSettings(EmailSettingsUpdateRequestDTO dto) {
        Map<String, Configuration> configs = configurationRepository.findAllByNameIn(ConfigNames.EMAIL_CONFIG_NAMES).stream()
                .collect(Collectors.toMap(Configuration::getName, Function.identity()));

        configs.get(ConfigNames.MAIL_HOST).setValue(dto.host());
        configs.get(ConfigNames.MAIL_PORT).setValue(String.valueOf(dto.port()));
        configs.get(ConfigNames.MAIL_USERNAME).setValue(dto.username());
        configs.get(ConfigNames.MAIL_FROM).setValue(dto.fromAddress());
        configs.get(ConfigNames.MAIL_SEND_COPY_TO_SENDER).setValue(String.valueOf(dto.sendCopyToSender()));

        if (dto.password() != null && !dto.password().isBlank()) {
            configs.get(ConfigNames.MAIL_PASSWORD).setValue(dto.password());
        }
    }

}

