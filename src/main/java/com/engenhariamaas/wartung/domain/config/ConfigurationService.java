package com.engenhariamaas.wartung.domain.config;

import com.engenhariamaas.wartung.domain.config.dto.request.EmailSettingsUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.config.dto.response.ConfigurationResponseDTO;
import com.engenhariamaas.wartung.domain.config.dto.response.EmailSettingsResponseDTO;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfigurationService {

    /** Tamanho da coluna VAL_CONFIG. */
    private static final int VALUE_MAX_LENGTH = 100;

    /** Limite dos parâmetros em dias, para a soma com a data de hoje nunca estourar. */
    private static final int MAX_DAYS = 365;

    /** Mesmo teto do upload definido em spring.servlet.multipart.max-file-size. */
    private static final int MAX_FILE_SIZE_MB_LIMIT = 100;

    /** As rotinas automáticas e o upload leem estes parâmetros com parseInt a cada uso, então um valor fora da faixa os derrubaria. */
    private static final Map<String, IntRange> NUMERIC_RANGES = Map.of(
            ConfigNames.EXPIRATION_ALERT_DAYS, new IntRange(1, MAX_DAYS),
            ConfigNames.MAX_FILE_SIZE_MB, new IntRange(1, MAX_FILE_SIZE_MB_LIMIT),
            ConfigNames.REMINDER_DELETE_AFTER_DAYS, new IntRange(1, MAX_DAYS),
            ConfigNames.REMINDER_ALERT_DAYS, new IntRange(0, MAX_DAYS)
    );

    /** Extensões separadas por vírgula, sem ponto, como o FileUploadValidator as lê. */
    private static final Pattern EXTENSION_LIST = Pattern.compile("[a-z0-9]+(\\s*,\\s*[a-z0-9]+)*", Pattern.CASE_INSENSITIVE);

    /** Mesmo formato que a tela de configurações aceita, e o valor vira o destino do link de contato do assistente. */
    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");

    private record IntRange(int min, int max) {
        boolean contains(String text) {
            try {
                int number = Integer.parseInt(text);
                return number >= min && number <= max;
            } catch (NumberFormatException ex) {
                return false;
            }
        }
    }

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

    @Transactional(readOnly = true)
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

        configs.forEach(config -> requireValidValue(config.getName(), values.get(config.getName())));
        for (Configuration config : configs) {
            String newValue = values.get(config.getName()).trim();
            // Parâmetros alteram o comportamento das rotinas automáticas; o antes/depois explica mudanças.
            log.info("Configuration '{}' changed from '{}' to '{}'",
                    config.getName(), config.getValue(), newValue);
            config.setValue(newValue);
        }
    }

    /** Valida todos os valores antes de gravar o primeiro, para a atualização valer inteira ou não valer. */
    private void requireValidValue(String name, String value) {
        if (value == null || value.isBlank() || value.length() > VALUE_MAX_LENGTH || !matchesFormat(name, value.trim())) {
            throw new BusinessException("Invalid value for configuration '" + name + "'", "INVALID_CONFIGURATION_VALUE");
        }
    }

    private boolean matchesFormat(String name, String value) {
        IntRange range = NUMERIC_RANGES.get(name);
        if (range != null) {
            return range.contains(value);
        }
        if (ConfigNames.ALLOWED_FILE_EXTENSIONS.equals(name)) {
            return EXTENSION_LIST.matcher(value).matches();
        }
        return !ConfigNames.SUPPORT_EMAIL.equals(name) || EMAIL.matcher(value).matches();
    }

    @Transactional(readOnly = true)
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
        log.info("Email configuration changed: server {}:{}, user '{}', sender '{}', "
                        + "password {}",
                dto.host(), dto.port(), dto.username(), dto.fromAddress(),
                passwordChanged ? "changed" : "kept");
    }

}

