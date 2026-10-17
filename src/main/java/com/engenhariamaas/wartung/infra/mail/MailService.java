package com.engenhariamaas.wartung.infra.mail;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.util.Properties;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailService {

    /** Sem limite, um servidor SMTP que não responde prende a requisição de quem pediu o e-mail. */
    private static final String SMTP_TIMEOUT_MS = "15000";

    private final ConfigurationService configurationService;

    public void send(String to, String subject, String text) {
        send(to, subject, text, true);
    }

    /** {@code copyToSender} falso dispensa a cópia ao remetente, para avisos automáticos que a encheriam de cópias. */
    public void send(String to, String subject, String text, boolean copyToSender) {
        JavaMailSenderImpl sender = buildSender();

        long startedAt = System.currentTimeMillis();
        sender.send(buildMessage(to, subject, text, copyToSender));

        // Confirma a entrega ao SMTP, não a leitura. Corpo e senha SMTP nunca são registrados
        // (o corpo da recuperação contém o token de redefinição).
        log.info("Email '{}' sent to {} via {} in {}ms",
                subject, to, sender.getHost(), System.currentTimeMillis() - startedAt);
    }

    SimpleMailMessage buildMessage(String to, String subject, String text) {
        return buildMessage(to, subject, text, true);
    }

    private SimpleMailMessage buildMessage(String to, String subject, String text, boolean copyToSender) {
        String from = configurationService.getValue(ConfigNames.MAIL_FROM);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        if (copyToSender && configurationService.getBooleanValue(ConfigNames.MAIL_SEND_COPY_TO_SENDER)) {
            message.setBcc(from);
        }

        return message;
    }

    JavaMailSenderImpl buildSender() {
        String host = configurationService.getValue(ConfigNames.MAIL_HOST);
        if (host.isBlank()) {
            throw new IllegalStateException("Email settings are not configured");
        }

        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(host);
        sender.setPort(configurationService.getIntValue(ConfigNames.MAIL_PORT));
        sender.setUsername(configurationService.getValue(ConfigNames.MAIL_USERNAME));
        sender.setPassword(configurationService.getValue(ConfigNames.MAIL_PASSWORD));

        Properties props = sender.getJavaMailProperties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.connectiontimeout", SMTP_TIMEOUT_MS);
        props.put("mail.smtp.timeout", SMTP_TIMEOUT_MS);
        props.put("mail.smtp.writetimeout", SMTP_TIMEOUT_MS);

        return sender;
    }
}
