package com.engenhariamaas.wartung.domain.config;

import com.engenhariamaas.wartung.domain.config.dto.request.EmailSettingsUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.config.dto.response.ConfigurationResponseDTO;
import com.engenhariamaas.wartung.domain.config.dto.response.EmailSettingsResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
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

    public List<ConfigurationResponseDTO> findAll() {
        return configurationRepository.findAllByOrderByNameAsc().stream()
                .filter(config -> !ConfigNames.EMAIL_CONFIG_NAMES.contains(config.getName()))
                .map(ConfigurationResponseDTO::new)
                .toList();
    }

    @Transactional
    public void updateBatch(Map<String, String> values) {

        List<Configuration> configs = configurationRepository.findAllByNameIn(values.keySet()).stream()
                .filter(config -> !ConfigNames.EMAIL_CONFIG_NAMES.contains(config.getName()))
                .toList();

        for (Configuration config : configs) {
            String newValue = values.get(config.getName());
            // Parâmetros como dias de antecedência do alerta e retenção de lembretes
            // mudam o comportamento das rotinas automáticas; registrar o antes/depois
            // explica mudanças de comportamento do sistema sem ninguém ter tocado no código.
            log.info("Configuração '{}' alterada de '{}' para '{}'",
                    config.getName(), config.getValue(), newValue);
            config.setValue(newValue);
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

        boolean passwordChanged = dto.password() != null && !dto.password().isBlank();
        if (passwordChanged) {
            configs.get(ConfigNames.MAIL_PASSWORD).setValue(dto.password());
        }

        // A senha SMTP nunca é registrada - apenas o fato de ter sido trocada.
        log.info("Configuração de e-mail alterada: servidor {}:{}, usuário '{}', remetente '{}', "
                        + "senha {}",
                dto.host(), dto.port(), dto.username(), dto.fromAddress(),
                passwordChanged ? "alterada" : "mantida");
    }

}

