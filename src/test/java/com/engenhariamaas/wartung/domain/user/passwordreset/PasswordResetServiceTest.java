package com.engenhariamaas.wartung.domain.user.passwordreset;

import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import com.engenhariamaas.wartung.domain.user.preference.PreferenceNames;
import com.engenhariamaas.wartung.domain.user.preference.UserPreference;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceRepository;
import com.engenhariamaas.wartung.infra.mail.MailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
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
    private UserPreferenceRepository userPreferenceRepository;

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

    private void givenUserWithLanguage(String language) {
        ReflectionTestUtils.setField(service, "frontendUrl", "http://localhost");

        User user = new User();
        user.setId(1L);
        user.setUsername("ana");
        user.setEmail("ana@example.com");

        when(userRepository.findAllByEmailIgnoreCaseAndIsActiveTrue("ana@example.com")).thenReturn(List.of(user));
        when(userPreferenceRepository.findByUserIdAndName(1L, PreferenceNames.LANGUAGE)).thenReturn(
                language == null ? Optional.empty()
                        : Optional.of(new UserPreference(1L, PreferenceNames.LANGUAGE, language, user)));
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
