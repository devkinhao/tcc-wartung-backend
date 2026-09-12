package com.engenhariamaas.wartung.infra.mail;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.util.Properties;

@Service
@RequiredArgsConstructor
public class MailService {

    private final ConfigurationService configurationService;

    public void send(String to, String subject, String text) {
        JavaMailSenderImpl sender = buildSender();
        sender.send(buildMessage(to, subject, text));
    }

    SimpleMailMessage buildMessage(String to, String subject, String text) {
        String from = configurationService.getValue(ConfigNames.MAIL_FROM);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        if (configurationService.getBooleanValue(ConfigNames.MAIL_SEND_COPY_TO_SENDER)) {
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

        return sender;
    }
}
