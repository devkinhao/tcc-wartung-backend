package com.engenhariamaas.wartung.domain.user;

import com.engenhariamaas.wartung.domain.config.FileUploadValidator;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.user.dto.request.UserCreateRequestDTO;
import com.engenhariamaas.wartung.domain.user.dto.request.UserPasswordUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.user.dto.request.UserUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.user.dto.response.UserResponseDTO;
import com.engenhariamaas.wartung.domain.user.permission.Permission;
import com.engenhariamaas.wartung.domain.user.permission.PermissionRepository;
import com.engenhariamaas.wartung.domain.user.preference.PreferenceNames;
import com.engenhariamaas.wartung.domain.user.preference.UserPreference;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceRepository;
import com.engenhariamaas.wartung.infra.image.AvatarImageProcessor;
import com.engenhariamaas.wartung.infra.logging.FieldChanges;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileUploadValidator fileUploadValidator;
    private final AvatarImageProcessor avatarImageProcessor;

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    /** Usuário criado na migração inicial; não pode ser excluído nem perder o perfil de administrador, garantindo que o sistema sempre tenha um. */
    private static final String SYSTEM_ADMIN_USERNAME = "admin";

    private static final Map<String, String> DEFAULT_PREFERENCES = Map.of(
            PreferenceNames.LANGUAGE, PreferenceNames.LANGUAGE_PT_BR,
            PreferenceNames.THEME, "light",
            PreferenceNames.SHOW_NOTIFICATIONS, "true",
            PreferenceNames.CHATBOT_ENABLED, "true",
            // Som é opt-in: o indicador visual já avisa por conta própria.
            PreferenceNames.NOTIFICATION_SOUND_ENABLED, "false"
    );

    @Transactional(readOnly = true)
    public UserResponseDTO findByUsername(String username) {

        User user = findByUsernameOrThrow(username);

        return new UserResponseDTO(user);
    }

    @Transactional(readOnly = true)
    public Optional<AvatarImageProcessor.ProcessedImage> findAvatar(Long id) {

        User user = findOrThrow(id);

        if (user.getAvatar() == null) {
            return Optional.empty();
        }

        return Optional.of(new AvatarImageProcessor.ProcessedImage(user.getAvatar(), user.getAvatarContentType()));
    }

    @Transactional(readOnly = true)
    public UserResponseDTO findById(Long id) {
        return userRepository.findByIdAndIsActiveTrue(id)
                .map(UserResponseDTO::new)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> findAll() {
        return userRepository.findAllByIsActiveTrueOrderByUsernameAsc()
                .stream()
                .map(UserResponseDTO::new)
                .toList();
    }

    @Transactional
    public UserResponseDTO create(UserCreateRequestDTO dto) {

        if (userRepository.findByUsernameAndIsActiveTrue(dto.username()).isPresent()) {
            throw new BusinessException("Username already exists", "USERNAME_ALREADY_EXISTS");
        }

        Set<Permission> permissions = findPermissions(dto.permissions() == null ? Set.of() : dto.permissions());

        User user = new User();
        user.setUsername(dto.username());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setFullName(dto.fullName());
        user.setCpf(dto.cpf());
        user.setEmail(dto.email());
        user.setMobilePhone(dto.mobilePhone());
        user.setCreaNumber(dto.creaNumber());
        user.setProfession(dto.profession());
        user.setPermissions(permissions);

        userRepository.save(user);

        DEFAULT_PREFERENCES.forEach((name, value) -> {
            userPreferenceRepository.save(
                    new UserPreference(
                            user.getId(),
                            name,
                            value,
                            null
                    )
            );
        });

        log.info("User created: '{}' (id={}, name '{}', permissions {})",
                user.getUsername(), user.getId(), user.getFullName(),
                permissions.stream().map(Permission::getName).sorted().toList());

        return new UserResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO update(Long id, UserUpdateRequestDTO dto) {

        User user = findOrThrow(id);

        FieldChanges changes = applyProfile(user, dto);

        if (changes.hasChanges()) {
            log.info("User '{}' (id={}) changed: {}", user.getUsername(), id, changes);
        }

        return new UserResponseDTO(user);
    }

    @Transactional
    public void updatePassword(String username, UserPasswordUpdateRequestDTO dto) {

        User user = findByUsernameOrThrow(username);

        if (!passwordEncoder.matches(dto.currentPassword(), user.getPassword())) {
            throw new BusinessException("Current password is invalid", "INVALID_CURRENT_PASSWORD");
        }

        if (passwordEncoder.matches(dto.newPassword(), user.getPassword())) {
            throw new BusinessException("New password must be different from the current one", "NEW_PASSWORD_SAME_AS_CURRENT");
        }

        user.setPassword(passwordEncoder.encode(dto.newPassword()));

        log.info("User '{}' changed their own password", username);
    }

    @Transactional
    public void resetPassword(Long userId, String newPassword) {

        User user = findOrThrow(userId);

        user.setPassword(passwordEncoder.encode(newPassword));

        // Operação sensível: sempre registrada (o executor vem do MDC).
        log.warn("Password of user '{}' (id={}) reset by an administrator",
                user.getUsername(), userId);
    }

    @Transactional
    public void updateMyProfile(String username, UserUpdateRequestDTO dto) {

        User user = findByUsernameOrThrow(username);

        FieldChanges changes = applyProfile(user, dto);

        if (changes.hasChanges()) {
            log.info("User '{}' changed their own profile: {}", username, changes);
        }
    }

    /** Campos comuns à edição por administrador e à edição do próprio perfil. */
    private static FieldChanges applyProfile(User user, UserUpdateRequestDTO dto) {
        FieldChanges changes = new FieldChanges()
                .compare("name", user.getFullName(), dto.fullName())
                .compare("CPF", user.getCpf(), dto.cpf())
                .compare("email", user.getEmail(), dto.email())
                .compare("mobile phone", user.getMobilePhone(), dto.mobilePhone())
                .compare("CREA", user.getCreaNumber(), dto.creaNumber())
                .compare("profession", user.getProfession(), dto.profession());

        user.setFullName(dto.fullName());
        user.setCpf(dto.cpf());
        user.setEmail(dto.email());
        user.setMobilePhone(dto.mobilePhone());
        user.setCreaNumber(dto.creaNumber());
        user.setProfession(dto.profession());

        return changes;
    }

    @Transactional
    public void updateMyAvatar(String username, MultipartFile file) {

        if (file.isEmpty()) {
            throw new BusinessException("Avatar file is required", "AVATAR_FILE_REQUIRED");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("Invalid image type", "INVALID_IMAGE_TYPE");
        }

        fileUploadValidator.validateSize(file);

        User user = findByUsernameOrThrow(username);

        try {
            AvatarImageProcessor.ProcessedImage processed =
                    avatarImageProcessor.process(file.getBytes(), file.getContentType());

            user.setAvatar(processed.content());
            user.setAvatarContentType(processed.contentType());
        } catch (IOException e) {
            throw new BusinessException("Error processing avatar", "AVATAR_PROCESSING_ERROR");
        }
    }

    @Transactional
    public void removeMyAvatar(String username) {

        User user = findByUsernameOrThrow(username);

        user.setAvatar(null);
        user.setAvatarContentType(null);
    }

    @Transactional
    public void updatePermissions(Long userId, Set<String> permissionNames, String currentUsername) {

        User user = findOrThrow(userId);

        Set<Permission> permissions = findPermissions(permissionNames);

        if (!permissionNames.contains(ROLE_ADMIN)) {
            if (SYSTEM_ADMIN_USERNAME.equals(user.getUsername())) {
                throw new BusinessException("The system administrator must keep the administrator permission", "SYSTEM_ADMIN_PROTECTED");
            }
            // Só um administrador altera permissões; se ninguém pode tirar o próprio perfil, sempre sobra quem agiu.
            if (Objects.equals(user.getUsername(), currentUsername)) {
                throw new BusinessException("Cannot remove your own administrator permission", "CANNOT_REMOVE_OWN_ADMIN");
            }
        }

        user.setPermissions(permissions);
        // Trocar só as permissões não altera a linha do usuário, então a data da alteração é marcada à mão.
        user.setUpdatedAt(LocalDateTime.now());

        log.warn("Permissions of user '{}' (id={}) changed to {}",
                user.getUsername(), userId, permissionNames);
    }

    /** Busca as permissões pelo nome e recusa a lista se algum nome não existir. */
    private Set<Permission> findPermissions(Set<String> permissionNames) {

        Set<Permission> permissions =
                new HashSet<>(permissionRepository.findByNameIn(permissionNames));

        if (permissions.size() != permissionNames.size()) {
            throw new BusinessException("One or more permissions are invalid", "INVALID_PERMISSIONS");
        }

        return permissions;
    }

    @Transactional
    public void registerAccess(String username) {
        userRepository.updateLastAccess(username, LocalDateTime.now());
    }

    @Transactional
    public void delete(Long id, String currentUsername) {
        User user = findOrThrow(id);

        if (Objects.equals(user.getUsername(), currentUsername)) {
            throw new BusinessException("Cannot delete your own user", "CANNOT_DELETE_SELF");
        }

        if (SYSTEM_ADMIN_USERNAME.equals(user.getUsername())) {
            throw new BusinessException("The system administrator cannot be deleted", "SYSTEM_ADMIN_PROTECTED");
        }

        user.setIsActive(false);

        log.info("User '{}' (id={}) deactivated", user.getUsername(), id);
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    private User findByUsernameOrThrow(String username) {
        return userRepository.findByUsernameAndIsActiveTrue(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }
}
