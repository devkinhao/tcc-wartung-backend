package com.engenhariamaas.wartung.domain.user.passwordreset;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceService;
import com.engenhariamaas.wartung.infra.mail.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final Duration TOKEN_VALIDITY = Duration.ofMinutes(30);

    private final UserRepository userRepository;
    private final UserPreferenceService userPreferenceService;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    // Sem @Transactional de propósito: o envio do e-mail não deve segurar a conexão do banco enquanto espera o SMTP.
    public void requestReset(String email) {

        List<User> users = userRepository.findAllByEmailIgnoreCaseAndIsActiveTrue(email);

        for (User user : users) {
            tokenRepository.deleteSupersededAndExpired(user.getId(), LocalDateTime.now());

            String token = UUID.randomUUID().toString();

            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setToken(token);
            resetToken.setUser(user);
            resetToken.setExpiresAt(LocalDateTime.now().plus(TOKEN_VALIDITY));
            tokenRepository.save(resetToken);

            String recipientName = user.displayName();

            String language = userPreferenceService.languageOf(user.getId());
            // O usuário ainda não está autenticado: o idioma vai no link para a tela abrir igual ao e-mail.
            String link = frontendUrl + "/reset-password?token=" + token
                    + (language != null ? "&lang=" + language : "");
            PasswordResetEmail message = PasswordResetEmail.of(language, recipientName, link, TOKEN_VALIDITY.toMinutes());

            try {
                mailService.send(user.getEmail(), message.subject(), message.body());
            } catch (Exception ex) {
                log.error("Failed to send password reset email to user {}", user.getId(), ex);
            }
        }
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {

        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .filter(this::isUsable)
                .orElseThrow(() -> new BusinessException("Invalid or expired token", "INVALID_RESET_TOKEN"));

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        resetToken.setUsedAt(LocalDateTime.now());
    }

    /** O usuário pode ter sido desativado depois de pedir a redefinição. */
    private boolean isUsable(PasswordResetToken token) {
        return token.getUsedAt() == null
                && !token.getExpiresAt().isBefore(LocalDateTime.now())
                && Boolean.TRUE.equals(token.getUser().getIsActive());
    }
}
