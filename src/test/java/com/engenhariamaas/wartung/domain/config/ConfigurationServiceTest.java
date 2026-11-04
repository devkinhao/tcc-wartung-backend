package com.engenhariamaas.wartung.domain.config;

import com.engenhariamaas.wartung.domain.config.dto.request.EmailSettingsUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.config.dto.response.EmailSettingsResponseDTO;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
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

    @Test
    void updateBatchShouldRejectNumericConfigWithInvalidValue() {
        for (String invalid : List.of("abc", "0", "-5", "366", "99999999999", "3.5")) {
            Configuration alertDays = configOf(ConfigNames.EXPIRATION_ALERT_DAYS, "30");
            when(configurationRepository.findAllByNameIn(any())).thenReturn(List.of(alertDays));

            assertThatThrownBy(() -> configurationService.updateBatch(Map.of(ConfigNames.EXPIRATION_ALERT_DAYS, invalid)))
                    .as("valor %s", invalid)
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("code", "INVALID_CONFIGURATION_VALUE");

            assertThat(alertDays.getValue()).isEqualTo("30");
        }
    }

    @Test
    void updateBatchShouldAcceptReminderAlertDaysZero() {
        Configuration reminderAlert = configOf(ConfigNames.REMINDER_ALERT_DAYS, "1");
        when(configurationRepository.findAllByNameIn(any())).thenReturn(List.of(reminderAlert));

        configurationService.updateBatch(Map.of(ConfigNames.REMINDER_ALERT_DAYS, "0"));

        assertThat(reminderAlert.getValue()).isEqualTo("0");
    }

    @Test
    void updateBatchShouldRejectMaxFileSizeAboveUploadLimit() {
        Configuration maxSize = configOf(ConfigNames.MAX_FILE_SIZE_MB, "10");
        when(configurationRepository.findAllByNameIn(any())).thenReturn(List.of(maxSize));

        assertThatThrownBy(() -> configurationService.updateBatch(Map.of(ConfigNames.MAX_FILE_SIZE_MB, "101")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void updateBatchShouldRejectMalformedExtensionList() {
        for (String invalid : List.of("pdf,,doc", ".pdf,doc", "pdf;doc", "pdf, d oc", "pdf,")) {
            Configuration extensions = configOf(ConfigNames.ALLOWED_FILE_EXTENSIONS, "pdf");
            when(configurationRepository.findAllByNameIn(any())).thenReturn(List.of(extensions));

            assertThatThrownBy(() -> configurationService.updateBatch(Map.of(ConfigNames.ALLOWED_FILE_EXTENSIONS, invalid)))
                    .as("valor %s", invalid)
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Test
    void updateBatchShouldRejectMalformedSupportEmail() {
        for (String invalid : List.of("suporte", "suporte@", "@dominio.com", "suporte@dominio", "su porte@dominio.com")) {
            Configuration supportEmail = configOf(ConfigNames.SUPPORT_EMAIL, "suporte@dominio.com");
            when(configurationRepository.findAllByNameIn(any())).thenReturn(List.of(supportEmail));

            assertThatThrownBy(() -> configurationService.updateBatch(Map.of(ConfigNames.SUPPORT_EMAIL, invalid)))
                    .as("valor %s", invalid)
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("code", "INVALID_CONFIGURATION_VALUE");

            assertThat(supportEmail.getValue()).isEqualTo("suporte@dominio.com");
        }
    }

    @Test
    void updateBatchShouldAcceptWellFormedSupportEmail() {
        Configuration supportEmail = configOf(ConfigNames.SUPPORT_EMAIL, "antigo@dominio.com");
        when(configurationRepository.findAllByNameIn(any())).thenReturn(List.of(supportEmail));

        configurationService.updateBatch(Map.of(ConfigNames.SUPPORT_EMAIL, " novo@dominio.com "));

        assertThat(supportEmail.getValue()).isEqualTo("novo@dominio.com");
    }

    @Test
    void updateBatchShouldRejectValueLongerThanColumn() {
        Configuration extensions = configOf(ConfigNames.ALLOWED_FILE_EXTENSIONS, "pdf");
        when(configurationRepository.findAllByNameIn(any())).thenReturn(List.of(extensions));

        assertThatThrownBy(() -> configurationService.updateBatch(
                Map.of(ConfigNames.ALLOWED_FILE_EXTENSIONS, "a".repeat(101))))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void updateBatchShouldNotChangeAnyConfigWhenOneValueIsInvalid() {
        Configuration alertDays = configOf(ConfigNames.EXPIRATION_ALERT_DAYS, "30");
        Configuration maxSize = configOf(ConfigNames.MAX_FILE_SIZE_MB, "10");
        when(configurationRepository.findAllByNameIn(any())).thenReturn(List.of(alertDays, maxSize));

        assertThatThrownBy(() -> configurationService.updateBatch(
                Map.of(ConfigNames.EXPIRATION_ALERT_DAYS, "45", ConfigNames.MAX_FILE_SIZE_MB, "dez")))
                .isInstanceOf(BusinessException.class);

        assertThat(alertDays.getValue()).isEqualTo("30");
        assertThat(maxSize.getValue()).isEqualTo("10");
    }

    @Test
    void updateBatchShouldStoreValidValuesTrimmed() {
        Configuration alertDays = configOf(ConfigNames.EXPIRATION_ALERT_DAYS, "30");
        Configuration extensions = configOf(ConfigNames.ALLOWED_FILE_EXTENSIONS, "pdf");
        when(configurationRepository.findAllByNameIn(any())).thenReturn(List.of(alertDays, extensions));

        configurationService.updateBatch(
                Map.of(ConfigNames.EXPIRATION_ALERT_DAYS, " 45 ", ConfigNames.ALLOWED_FILE_EXTENSIONS, "pdf, PNG ,jpg"));

        assertThat(alertDays.getValue()).isEqualTo("45");
        assertThat(extensions.getValue()).isEqualTo("pdf, PNG ,jpg");
    }

    @Test
    void findAllShouldExcludeEmailConfigKeys() {
        Configuration alertDays = new Configuration();
        alertDays.setName(ConfigNames.EXPIRATION_ALERT_DAYS);
        alertDays.setValue("30");

        Configuration mailHost = new Configuration();
        mailHost.setName(ConfigNames.MAIL_HOST);
        mailHost.setValue("smtp.example.com");

        when(configurationRepository.findAllByOrderByNameAsc()).thenReturn(List.of(alertDays, mailHost));

        assertThat(configurationService.findAll())
                .extracting("name")
                .containsExactly(ConfigNames.EXPIRATION_ALERT_DAYS);
    }

    @Test
    void updateBatchShouldIgnoreEmailConfigKeys() {
        Configuration mailHost = new Configuration();
        mailHost.setName(ConfigNames.MAIL_HOST);
        mailHost.setValue("old-host");

        when(configurationRepository.findAllByNameIn(any())).thenReturn(List.of(mailHost));

        configurationService.updateBatch(Map.of(ConfigNames.MAIL_HOST, "new-host"));

        assertThat(mailHost.getValue()).isEqualTo("old-host");
    }

    @Test
    void getEmailSettingsShouldReportHasPasswordFalseWhenBlank() {
        when(configurationRepository.findAllByNameIn(ConfigNames.EMAIL_CONFIG_NAMES))
                .thenReturn(emailConfigs("smtp.example.com", "587", "user", "", "user@example.com", false));

        EmailSettingsResponseDTO result = configurationService.getEmailSettings();

        assertThat(result.host()).isEqualTo("smtp.example.com");
        assertThat(result.port()).isEqualTo(587);
        assertThat(result.username()).isEqualTo("user");
        assertThat(result.fromAddress()).isEqualTo("user@example.com");
        assertThat(result.hasPassword()).isFalse();
        assertThat(result.sendCopyToSender()).isFalse();
    }

    @Test
    void getEmailSettingsShouldReportHasPasswordTrueWhenSet() {
        when(configurationRepository.findAllByNameIn(ConfigNames.EMAIL_CONFIG_NAMES))
                .thenReturn(emailConfigs("smtp.example.com", "587", "user", "secret", "user@example.com", true));

        EmailSettingsResponseDTO result = configurationService.getEmailSettings();
        assertThat(result.hasPassword()).isTrue();
        assertThat(result.sendCopyToSender()).isTrue();
    }

    @Test
    void updateEmailSettingsShouldKeepCurrentPasswordWhenBlank() {
        List<Configuration> configs = emailConfigs("old-host", "25", "old-user", "old-secret", "old@example.com", false);
        when(configurationRepository.findAllByNameIn(ConfigNames.EMAIL_CONFIG_NAMES)).thenReturn(configs);

        configurationService.updateEmailSettings(
                new EmailSettingsUpdateRequestDTO("new-host", 587, "new-user", "", "new@example.com", true));

        Map<String, String> byName = configs.stream()
                .collect(Collectors.toMap(Configuration::getName, Configuration::getValue));

        assertThat(byName.get(ConfigNames.MAIL_HOST)).isEqualTo("new-host");
        assertThat(byName.get(ConfigNames.MAIL_PORT)).isEqualTo("587");
        assertThat(byName.get(ConfigNames.MAIL_USERNAME)).isEqualTo("new-user");
        assertThat(byName.get(ConfigNames.MAIL_FROM)).isEqualTo("new@example.com");
        assertThat(byName.get(ConfigNames.MAIL_PASSWORD)).isEqualTo("old-secret");
        assertThat(byName.get(ConfigNames.MAIL_SEND_COPY_TO_SENDER)).isEqualTo("true");
    }

    @Test
    void updateEmailSettingsShouldOverwritePasswordWhenProvided() {
        List<Configuration> configs = emailConfigs("host", "587", "user", "old-secret", "from@example.com", false);
        when(configurationRepository.findAllByNameIn(ConfigNames.EMAIL_CONFIG_NAMES)).thenReturn(configs);

        configurationService.updateEmailSettings(
                new EmailSettingsUpdateRequestDTO("host", 587, "user", "new-secret", "from@example.com", false));

        Configuration password = configs.stream()
                .filter(c -> c.getName().equals(ConfigNames.MAIL_PASSWORD))
                .findFirst().orElseThrow();

        assertThat(password.getValue()).isEqualTo("new-secret");
    }

    private static List<Configuration> emailConfigs(
            String host, String port, String username, String password, String from, boolean sendCopyToSender) {
        return List.of(
                configOf(ConfigNames.MAIL_HOST, host),
                configOf(ConfigNames.MAIL_PORT, port),
                configOf(ConfigNames.MAIL_USERNAME, username),
                configOf(ConfigNames.MAIL_PASSWORD, password),
                configOf(ConfigNames.MAIL_FROM, from),
                configOf(ConfigNames.MAIL_SEND_COPY_TO_SENDER, String.valueOf(sendCopyToSender))
        );
    }

    private static Configuration configOf(String name, String value) {
        Configuration config = new Configuration();
        config.setName(name);
        config.setValue(value);
        return config;
    }
}
