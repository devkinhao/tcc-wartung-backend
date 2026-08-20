package com.engenhariamaas.wartung.domain.user.passwordreset;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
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
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    /**
     * Sempre "sucede" do ponto de vista do chamador, exista ou não um usuário com
     * esse e-mail — revelar a diferença permitiria enumerar contas cadastradas.
     */
    @Transactional
    public void requestReset(String email) {

        List<User> users = userRepository.findAllByEmailIgnoreCaseAndIsActiveTrue(email);

        for (User user : users) {
            String token = UUID.randomUUID().toString();

            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setToken(token);
            resetToken.setUser(user);
            resetToken.setExpiresAt(LocalDateTime.now().plus(TOKEN_VALIDITY));
            tokenRepository.save(resetToken);

            String link = frontendUrl + "/reset-password?token=" + token;
            String recipientName = user.getFullName() != null ? user.getFullName() : user.getUsername();

            try {
                mailService.send(
                        user.getEmail(),
                        "Redefinição de senha - Wartung",
                        "Olá, " + recipientName + "!\n\n"
                                + "Recebemos uma solicitação para redefinir a senha da sua conta.\n"
                                + "Clique no link abaixo para criar uma nova senha:\n\n"
                                + link + "\n\n"
                                + "Esse link expira em 30 minutos. Se você não solicitou essa alteração, "
                                + "ignore este e-mail."
                );
            } catch (Exception ex) {
                // Não propaga: uma falha no envio não pode diferenciar a resposta
                // (para quem solicitou) de um e-mail simplesmente não cadastrado.
                log.error("Failed to send password reset email to user {}", user.getId(), ex);
            }
        }
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {

        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new BusinessException("Invalid or expired token", "INVALID_RESET_TOKEN"));

        if (resetToken.getUsedAt() != null || resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Invalid or expired token", "INVALID_RESET_TOKEN");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        resetToken.setUsedAt(LocalDateTime.now());
    }
}
