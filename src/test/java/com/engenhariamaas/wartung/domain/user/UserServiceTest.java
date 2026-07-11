package com.engenhariamaas.wartung.domain.user;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.user.dto.request.UserPasswordUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.user.permission.PermissionRepository;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserPreferenceRepository userPreferenceRepository;
    @Mock
    private PermissionRepository permissionRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void updatePasswordShouldRejectWrongCurrentPassword() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("encoded-old-password");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded-old-password")).thenReturn(false);

        UserPasswordUpdateRequestDTO dto = new UserPasswordUpdateRequestDTO("wrong-password", "new-password");

        assertThatThrownBy(() -> userService.updatePassword("alice", dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Current password is invalid");

        assertThat(user.getPassword()).isEqualTo("encoded-old-password");
    }

    @Test
    void updatePasswordShouldEncodeNewPasswordWhenCurrentMatches() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("encoded-old-password");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("correct-password", "encoded-old-password")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-new-password");

        UserPasswordUpdateRequestDTO dto = new UserPasswordUpdateRequestDTO("correct-password", "new-password");

        userService.updatePassword("alice", dto);

        assertThat(user.getPassword()).isEqualTo("encoded-new-password");
    }
}
