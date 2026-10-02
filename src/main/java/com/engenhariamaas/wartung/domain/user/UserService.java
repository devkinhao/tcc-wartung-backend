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
import jakarta.persistence.EntityNotFoundException;
import com.engenhariamaas.wartung.infra.image.AvatarImageProcessor;
import com.engenhariamaas.wartung.infra.logging.FieldChanges;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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

    private static final Map<String, String> DEFAULT_PREFERENCES = Map.of(
            PreferenceNames.LANGUAGE, "pt_BR",
            PreferenceNames.THEME, "light",
            PreferenceNames.SHOW_NOTIFICATIONS, "true",
            PreferenceNames.CHATBOT_ENABLED, "true",
            // Som é opt-in: um aviso sonoro surpreendendo quem nunca pediu é mais
            // irritante do que útil — o indicador visual já avisa por conta própria.
            PreferenceNames.NOTIFICATION_SOUND_ENABLED, "false"
    );

    @Transactional(readOnly = true)
    public UserResponseDTO findByUsername(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return new UserResponseDTO(user);
    }

    public ResponseEntity<byte[]> getAvatarByUserId(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (user.getAvatar() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(user.getAvatarContentType()))
                .body(user.getAvatar());
    }

    public UserResponseDTO findById(Long id) {
        return userRepository.findByIdAndIsActiveTrue(id)
                .map(UserResponseDTO::new)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    public List<UserResponseDTO> findAll() {
        return userRepository.findAllByIsActiveTrueOrderByUsernameAsc()
                .stream()
                .map(UserResponseDTO::new)
                .toList();
    }

    @Transactional
    public UserResponseDTO create(UserCreateRequestDTO dto) {

        if (userRepository.findByUsername(dto.username()).isPresent()) {
            throw new BusinessException("Username already exists", "USERNAME_ALREADY_EXISTS");
        }

        User user = new User();
        user.setUsername(dto.username());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setFullName(dto.fullName());
        user.setCpf(dto.cpf());
        user.setEmail(dto.email());
        user.setCreaNumber(dto.creaNumber());
        user.setProfession(dto.profession());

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

        log.info("Usuário criado: '{}' (id={}, nome '{}')",
                user.getUsername(), user.getId(), user.getFullName());

        return new UserResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO update(Long id, UserUpdateRequestDTO dto) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        FieldChanges changes = userChanges(user, dto);

        user.setFullName(dto.fullName());
        user.setCpf(dto.cpf());
        user.setEmail(dto.email());
        user.setCreaNumber(dto.creaNumber());
        user.setProfession(dto.profession());

        if (changes.hasChanges()) {
            log.info("Usuário '{}' (id={}) alterado: {}", user.getUsername(), id, changes);
        }

        return new UserResponseDTO(user);
    }

    @Transactional
    public void updatePassword(String username, UserPasswordUpdateRequestDTO dto) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!passwordEncoder.matches(dto.currentPassword(), user.getPassword())) {
            throw new BusinessException("Current password is invalid", "INVALID_CURRENT_PASSWORD");
        }

        user.setPassword(passwordEncoder.encode(dto.newPassword()));

        log.info("Usuário '{}' alterou a própria senha", username);
    }

    @Transactional
    public void resetPassword(Long userId, String newPassword) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));

        // Um administrador redefinindo a senha de outra pessoa: operação sensível,
        // sempre registrada. Quem executou vem do MDC.
        log.warn("Senha do usuário '{}' (id={}) redefinida por um administrador",
                user.getUsername(), userId);
    }

    @Transactional
    public void updateMyProfile(String username, UserUpdateRequestDTO dto) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        FieldChanges changes = userChanges(user, dto);

        user.setFullName(dto.fullName());
        user.setCpf(dto.cpf());
        user.setEmail(dto.email());
        user.setCreaNumber(dto.creaNumber());
        user.setProfession(dto.profession());

        if (changes.hasChanges()) {
            log.info("Usuário '{}' alterou o próprio perfil: {}", username, changes);
        }
    }

    /** Campos comuns à edição por administrador e à edição do próprio perfil. */
    private static FieldChanges userChanges(User user, UserUpdateRequestDTO dto) {
        return new FieldChanges()
                .compare("nome", user.getFullName(), dto.fullName())
                .compare("CPF", user.getCpf(), dto.cpf())
                .compare("e-mail", user.getEmail(), dto.email())
                .compare("CREA", user.getCreaNumber(), dto.creaNumber())
                .compare("profissão", user.getProfession(), dto.profession());
    }

    @Transactional
    public void updateMyAvatar(String username, MultipartFile file) {

        if (file.isEmpty()) {
            throw new BusinessException("Avatar file is required", "AVATAR_FILE_REQUIRED");
        }

        if (!file.getContentType().startsWith("image/")) {
            throw new BusinessException("Invalid image type", "INVALID_IMAGE_TYPE");
        }

        fileUploadValidator.validateSize(file);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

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

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setAvatar(null);
        user.setAvatarContentType(null);
    }

    @Transactional
    public void updatePermissions(Long userId, Set<String> permissionNames) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Set<Permission> permissions =
                new HashSet<>(permissionRepository.findByNameIn(permissionNames));

        if (permissions.size() != permissionNames.size()) {
            throw new BusinessException("One or more permissions are invalid", "INVALID_PERMISSIONS");
        }

        if (wouldLeaveSystemWithoutAdmin(user, permissionNames.contains(ROLE_ADMIN))) {
            throw new BusinessException("Cannot remove the last administrator", "LAST_ADMIN");
        }

        user.setPermissions(permissions);

        log.warn("Permissões do usuário '{}' (id={}) alteradas para {}",
                user.getUsername(), userId, permissionNames);
    }

    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (wouldLeaveSystemWithoutAdmin(user, false)) {
            throw new BusinessException("Cannot deactivate the last administrator", "LAST_ADMIN");
        }

        user.setIsActive(false);

        log.info("Usuário '{}' (id={}) inativado", user.getUsername(), id);
    }

    /**
     * True quando a operação deixaria o sistema sem nenhum administrador ativo:
     * o alvo é um admin ativo, deixa de ser admin ({@code keepsAdmin} == false) e
     * não há outro admin ativo além dele.
     */
    private boolean wouldLeaveSystemWithoutAdmin(User user, boolean keepsAdmin) {
        if (keepsAdmin) {
            return false;
        }

        boolean isActiveAdmin = Boolean.TRUE.equals(user.getIsActive())
                && user.getPermissions().stream().anyMatch(p -> ROLE_ADMIN.equals(p.getName()));
        if (!isActiveAdmin) {
            return false;
        }

        return userRepository.countActiveUsersWithPermissionExcluding(ROLE_ADMIN, user.getId()) == 0;
    }
}

