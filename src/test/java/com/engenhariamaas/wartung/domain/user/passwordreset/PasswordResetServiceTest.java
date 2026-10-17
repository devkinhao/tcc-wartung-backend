package com.engenhariamaas.wartung.domain.user.passwordreset;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceService;
import com.engenhariamaas.wartung.infra.mail.MailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordResetTokenRepository tokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private MailService mailService;
    @Mock
    private UserPreferenceService userPreferenceService;

    @InjectMocks
    private PasswordResetService service;

    @Test
    void requestResetShouldSendEmailInTheLanguagePreferredByTheUser() {
        givenUserWithLanguage("en_US");

        service.requestReset("ana@example.com");

        assertThat(sentSubject()).isEqualTo("Password reset - Wartung");
    }

    @Test
    void requestResetShouldDefaultToPortugueseWhenUserHasNoLanguagePreference() {
        givenUserWithLanguage(null);

        service.requestReset("ana@example.com");

        assertThat(sentSubject()).isEqualTo("Redefinição de senha - Wartung");
    }

    @Test
    void requestResetShouldPutTheUserLanguageInTheLink() {
        givenUserWithLanguage("en_US");

        service.requestReset("ana@example.com");

        assertThat(sentBody()).contains("/reset-password?token=").contains("&lang=en_US");
    }

    @Test
    void requestResetShouldOmitLanguageFromTheLinkWhenUserHasNoPreference() {
        givenUserWithLanguage(null);

        service.requestReset("ana@example.com");

        assertThat(sentBody()).doesNotContain("&lang=");
    }

    @Test
    void requestResetShouldInvalidatePreviousTokensOfTheUser() {
        givenUserWithLanguage(null);

        service.requestReset("ana@example.com");

        verify(tokenRepository).deleteSupersededAndExpired(eq(1L), any(LocalDateTime.class));
    }

    @Test
    void resetPasswordShouldChangeThePasswordAndMarkTheTokenAsUsed() {
        PasswordResetToken token = tokenOf(true, LocalDateTime.now().plusMinutes(5), null);
        when(tokenRepository.findByToken("abc")).thenReturn(Optional.of(token));
        when(passwordEncoder.encode("nova")).thenReturn("encoded");

        service.resetPassword("abc", "nova");

        assertThat(token.getUser().getPassword()).isEqualTo("encoded");
        assertThat(token.getUsedAt()).isNotNull();
    }

    @Test
    void resetPasswordShouldRejectUnknownUsedExpiredOrDeactivatedUserTokens() {
        when(tokenRepository.findByToken("desconhecido")).thenReturn(Optional.empty());
        when(tokenRepository.findByToken("usado")).thenReturn(Optional.of(
                tokenOf(true, LocalDateTime.now().plusMinutes(5), LocalDateTime.now().minusMinutes(1))));
        when(tokenRepository.findByToken("expirado")).thenReturn(Optional.of(
                tokenOf(true, LocalDateTime.now().minusMinutes(1), null)));
        when(tokenRepository.findByToken("desativado")).thenReturn(Optional.of(
                tokenOf(false, LocalDateTime.now().plusMinutes(5), null)));

        for (String token : List.of("desconhecido", "usado", "expirado", "desativado")) {
            assertThatThrownBy(() -> service.resetPassword(token, "nova"))
                    .as(token)
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("code", "INVALID_RESET_TOKEN");
        }
        verify(passwordEncoder, never()).encode(any());
    }

    private PasswordResetToken tokenOf(boolean userActive, LocalDateTime expiresAt, LocalDateTime usedAt) {
        User user = new User();
        user.setId(1L);
        user.setIsActive(userActive);
        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setExpiresAt(expiresAt);
        token.setUsedAt(usedAt);
        return token;
    }

    private void givenUserWithLanguage(String language) {
        ReflectionTestUtils.setField(service, "frontendUrl", "http://localhost");

        User user = new User();
        user.setId(1L);
        user.setUsername("ana");
        user.setEmail("ana@example.com");

        when(userRepository.findAllByEmailIgnoreCaseAndIsActiveTrue("ana@example.com")).thenReturn(List.of(user));
        when(userPreferenceService.languageOf(1L)).thenReturn(language);
    }

    private String sentBody() {
        ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
        verify(mailService).send(org.mockito.ArgumentMatchers.eq("ana@example.com"),
                org.mockito.ArgumentMatchers.anyString(), body.capture());
        return body.getValue();
    }

    private String sentSubject() {
        ArgumentCaptor<String> subject = ArgumentCaptor.forClass(String.class);
        verify(mailService).send(org.mockito.ArgumentMatchers.eq("ana@example.com"), subject.capture(),
                org.mockito.ArgumentMatchers.anyString());
        return subject.getValue();
    }
}
