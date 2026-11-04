package com.engenhariamaas.wartung.domain.user;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.user.dto.request.UserCreateRequestDTO;
import com.engenhariamaas.wartung.domain.user.dto.request.UserPasswordUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.user.dto.request.UserUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.user.permission.Permission;
import com.engenhariamaas.wartung.domain.user.permission.PermissionRepository;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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

        when(userRepository.findByUsernameAndIsActiveTrue("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded-old-password")).thenReturn(false);

        UserPasswordUpdateRequestDTO dto = new UserPasswordUpdateRequestDTO("wrong-password", "new-password");

        assertThatThrownBy(() -> userService.updatePassword("alice", dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Current password is invalid");

        assertThat(user.getPassword()).isEqualTo("encoded-old-password");
    }

    @Test
    void updatePasswordShouldRejectNewPasswordEqualToCurrent() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("encoded-old-password");

        when(userRepository.findByUsernameAndIsActiveTrue("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("same-password", "encoded-old-password")).thenReturn(true);

        UserPasswordUpdateRequestDTO dto = new UserPasswordUpdateRequestDTO("same-password", "same-password");

        assertThatThrownBy(() -> userService.updatePassword("alice", dto))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", "NEW_PASSWORD_SAME_AS_CURRENT");

        assertThat(user.getPassword()).isEqualTo("encoded-old-password");
    }

    @Test
    void updatePasswordShouldEncodeNewPasswordWhenCurrentMatches() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword("encoded-old-password");

        when(userRepository.findByUsernameAndIsActiveTrue("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("correct-password", "encoded-old-password")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-new-password");

        UserPasswordUpdateRequestDTO dto = new UserPasswordUpdateRequestDTO("correct-password", "new-password");

        userService.updatePassword("alice", dto);

        assertThat(user.getPassword()).isEqualTo("encoded-new-password");
    }

    @Test
    void updateMyAvatarShouldRejectFileWithoutContentType() {
        MockMultipartFile file = new MockMultipartFile("file", "foto", null, new byte[]{1, 2, 3});

        assertThatThrownBy(() -> userService.updateMyAvatar("alice", file))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", "INVALID_IMAGE_TYPE");
    }

    @Test
    void updateMyAvatarShouldRejectNonImageFile() {
        MockMultipartFile file = new MockMultipartFile("file", "doc.pdf", "application/pdf", new byte[]{1, 2, 3});

        assertThatThrownBy(() -> userService.updateMyAvatar("alice", file))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", "INVALID_IMAGE_TYPE");
    }

    private static User activeAdmin(String username) {
        User user = new User();
        user.setId(1L);
        user.setUsername(username);
        user.setIsActive(true);
        user.setPermissions(new HashSet<>(Set.of(new Permission(10L, "ROLE_ADMIN", "Administrador"))));
        return user;
    }

    @Test
    void updatePermissionsShouldRejectRemovingAdminRoleFromTheSystemAdmin() {
        User user = activeAdmin("admin");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(permissionRepository.findByNameIn(Set.of())).thenReturn(Set.of());

        assertThatThrownBy(() -> userService.updatePermissions(1L, Set.of(), "maria"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("system administrator");

        assertThat(user.getPermissions()).extracting(Permission::getName).containsExactly("ROLE_ADMIN");
    }

    @Test
    void updatePermissionsShouldAllowRemovingAdminRoleFromOtherUsers() {
        User user = activeAdmin("maria");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(permissionRepository.findByNameIn(Set.of())).thenReturn(Set.of());

        userService.updatePermissions(1L, Set.of(), "outro");

        assertThat(user.getPermissions()).isEmpty();
    }

    @Test
    void updatePermissionsShouldRejectRemovingYourOwnAdminRole() {
        User user = activeAdmin("maria");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(permissionRepository.findByNameIn(Set.of())).thenReturn(Set.of());

        assertThatThrownBy(() -> userService.updatePermissions(1L, Set.of(), "maria"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("your own administrator permission");

        assertThat(user.getPermissions()).extracting(Permission::getName).containsExactly("ROLE_ADMIN");
    }

    @Test
    void deleteShouldRejectDeletingTheSystemAdmin() {
        User user = activeAdmin("admin");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.delete(1L, "maria"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("system administrator");

        assertThat(user.getIsActive()).isTrue();
    }

    @Test
    void deleteShouldRejectDeletingTheLoggedInUser() {
        User user = activeAdmin("maria");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.delete(1L, "maria"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("your own user");

        assertThat(user.getIsActive()).isTrue();
    }

    @Test
    void registerAccessShouldStampTheLastAccessWithoutTouchingTheEntity() {
        userService.registerAccess("maria");

        verify(userRepository).updateLastAccess(eq("maria"), any());
    }

    @Test
    void updateMyProfileShouldStoreTheMobilePhone() {
        User user = activeAdmin("maria");

        when(userRepository.findByUsernameAndIsActiveTrue("maria")).thenReturn(Optional.of(user));

        userService.updateMyProfile("maria", new UserUpdateRequestDTO(
                "Maria", null, null, "(47) 99999-1234", null, null));

        assertThat(user.getMobilePhone()).isEqualTo("(47) 99999-1234");
    }

    @Test
    void updateMyProfileShouldClearTheMobilePhoneWhenItIsNotSent() {
        User user = activeAdmin("maria");
        user.setMobilePhone("(47) 99999-1234");

        when(userRepository.findByUsernameAndIsActiveTrue("maria")).thenReturn(Optional.of(user));

        userService.updateMyProfile("maria", new UserUpdateRequestDTO(
                "Maria", null, null, null, null, null));

        assertThat(user.getMobilePhone()).isNull();
    }

    @Test
    void updateShouldStoreTheMobilePhoneWhenAnAdministratorEditsTheUser() {
        User user = activeAdmin("maria");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.update(1L, new UserUpdateRequestDTO(
                "Maria Silva", null, null, "(47) 99999-1234", null, null));

        assertThat(user.getFullName()).isEqualTo("Maria Silva");
        assertThat(user.getMobilePhone()).isEqualTo("(47) 99999-1234");
    }

    @Test
    void updateShouldClearTheMobilePhoneWhenAnAdministratorDoesNotSendIt() {
        User user = activeAdmin("maria");
        user.setMobilePhone("(47) 99999-1234");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.update(1L, new UserUpdateRequestDTO(
                "Maria Silva", null, null, null, null, null));

        assertThat(user.getMobilePhone()).isNull();
    }

    @Test
    void createShouldRejectUnknownPermissionsWithoutSavingTheUser() {
        when(permissionRepository.findByNameIn(Set.of("ROLE_INEXISTENTE"))).thenReturn(Set.of());

        UserCreateRequestDTO dto = new UserCreateRequestDTO(
                "maria", "senha", "Maria", null, null, null, null, null, Set.of("ROLE_INEXISTENTE"));

        assertThatThrownBy(() -> userService.create(dto))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", "INVALID_PERMISSIONS");

        verify(userRepository, never()).save(any());
    }

    @Test
    void createShouldRejectWhenAnActiveUserHasTheUsername() {
        when(userRepository.findByUsernameAndIsActiveTrue("maria")).thenReturn(Optional.of(new User()));

        UserCreateRequestDTO dto = new UserCreateRequestDTO(
                "maria", "senha", "Maria", null, null, null, null, null, Set.of());

        assertThatThrownBy(() -> userService.create(dto))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", "USERNAME_ALREADY_EXISTS");

        verify(userRepository, never()).save(any());
    }

    @Test
    void createShouldAllowUsernameOfADeletedUser() {
        when(userRepository.findByUsernameAndIsActiveTrue("maria")).thenReturn(Optional.empty());
        when(permissionRepository.findByNameIn(Set.of())).thenReturn(Set.of());
        when(passwordEncoder.encode("senha")).thenReturn("encoded");

        UserCreateRequestDTO dto = new UserCreateRequestDTO(
                "maria", "senha", "Maria", null, null, null, null, null, Set.of());

        userService.create(dto);

        verify(userRepository).save(any(User.class));
    }

    @Test
    void updatePermissionsShouldStampTheUpdateDateBecauseTheUserRowDoesNotChange() {
        User user = activeAdmin("maria");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(permissionRepository.findByNameIn(Set.of())).thenReturn(Set.of());

        userService.updatePermissions(1L, Set.of(), "outro");

        assertThat(user.getUpdatedAt()).isNotNull();
    }
}
