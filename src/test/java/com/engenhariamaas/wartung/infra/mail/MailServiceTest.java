package com.engenhariamaas.wartung.infra.mail;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

// sender.send() não é testado: o JavaMailSenderImpl é criado a cada chamada (settings mudam em runtime).
// buildSender() e buildMessage() existem para testar a montagem sem rede.
@ExtendWith(MockitoExtension.class)
class MailServiceTest {

    @Mock
    private ConfigurationService configurationService;

    @InjectMocks
    private MailService mailService;

    @Test
    void buildSenderShouldWireHostPortAndAuthFromStoredConfig() {
        when(configurationService.getValue(ConfigNames.MAIL_HOST)).thenReturn("smtp.example.com");
        when(configurationService.getIntValue(ConfigNames.MAIL_PORT)).thenReturn(587);
        when(configurationService.getValue(ConfigNames.MAIL_USERNAME)).thenReturn("user@example.com");
        when(configurationService.getValue(ConfigNames.MAIL_PASSWORD)).thenReturn("secret");

        JavaMailSenderImpl sender = mailService.buildSender();

        assertThat(sender.getHost()).isEqualTo("smtp.example.com");
        assertThat(sender.getPort()).isEqualTo(587);
        assertThat(sender.getUsername()).isEqualTo("user@example.com");
        assertThat(sender.getPassword()).isEqualTo("secret");
        assertThat(sender.getJavaMailProperties().getProperty("mail.smtp.auth")).isEqualTo("true");
        assertThat(sender.getJavaMailProperties().getProperty("mail.smtp.starttls.enable")).isEqualTo("true");
    }

    @Test
    void buildSenderShouldSetSmtpTimeouts() {
        when(configurationService.getValue(ConfigNames.MAIL_HOST)).thenReturn("smtp.example.com");
        when(configurationService.getIntValue(ConfigNames.MAIL_PORT)).thenReturn(587);
        when(configurationService.getValue(ConfigNames.MAIL_USERNAME)).thenReturn("user@example.com");
        when(configurationService.getValue(ConfigNames.MAIL_PASSWORD)).thenReturn("secret");

        JavaMailSenderImpl sender = mailService.buildSender();

        assertThat(sender.getJavaMailProperties().getProperty("mail.smtp.connectiontimeout")).isEqualTo("15000");
        assertThat(sender.getJavaMailProperties().getProperty("mail.smtp.timeout")).isEqualTo("15000");
        assertThat(sender.getJavaMailProperties().getProperty("mail.smtp.writetimeout")).isEqualTo("15000");
    }

    @Test
    void buildSenderShouldThrowWhenHostNotConfigured() {
        when(configurationService.getValue(ConfigNames.MAIL_HOST)).thenReturn("");

        assertThatThrownBy(() -> mailService.buildSender())
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void buildMessageShouldNotSetBccWhenCopyToSenderDisabled() {
        when(configurationService.getValue(ConfigNames.MAIL_FROM)).thenReturn("from@example.com");
        when(configurationService.getBooleanValue(ConfigNames.MAIL_SEND_COPY_TO_SENDER)).thenReturn(false);

        SimpleMailMessage message = mailService.buildMessage("to@example.com", "Subject", "Body");

        assertThat(message.getFrom()).isEqualTo("from@example.com");
        assertThat(message.getTo()).containsExactly("to@example.com");
        assertThat(message.getBcc()).isNull();
    }

    @Test
    void buildMessageShouldBccSenderWhenCopyToSenderEnabled() {
        when(configurationService.getValue(ConfigNames.MAIL_FROM)).thenReturn("from@example.com");
        when(configurationService.getBooleanValue(ConfigNames.MAIL_SEND_COPY_TO_SENDER)).thenReturn(true);

        SimpleMailMessage message = mailService.buildMessage("to@example.com", "Subject", "Body");

        assertThat(message.getBcc()).containsExactly("from@example.com");
    }
}
