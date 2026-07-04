package com.engenhariamaas.inspection.domain.user;

import com.engenhariamaas.inspection.domain.exceptions.BusinessException;
import com.engenhariamaas.inspection.domain.user.dto.request.UserCreateRequestDTO;
import com.engenhariamaas.inspection.domain.user.dto.request.UserPasswordUpdateRequestDTO;
import com.engenhariamaas.inspection.domain.user.dto.request.UserUpdateRequestDTO;
import com.engenhariamaas.inspection.domain.user.dto.response.UserResponseDTO;
import com.engenhariamaas.inspection.domain.user.permission.Permission;
import com.engenhariamaas.inspection.domain.user.permission.PermissionRepository;
import com.engenhariamaas.inspection.domain.user.preference.PreferenceNames;
import com.engenhariamaas.inspection.domain.user.preference.UserPreference;
import com.engenhariamaas.inspection.domain.user.preference.UserPreferenceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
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
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;

    private static final Map<String, String> DEFAULT_PREFERENCES = Map.of(
            PreferenceNames.LANGUAGE, "pt_BR",
            PreferenceNames.THEME, "light",
            PreferenceNames.SHOW_NOTIFICATIONS, "true"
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
        return userRepository.findById(id)
                .map(UserResponseDTO::new)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    public List<UserResponseDTO> findAll() {
        return userRepository.findAllByOrderByUsernameAsc()
                .stream()
                .map(UserResponseDTO::new)
                .toList();
    }

    @Transactional
    public UserResponseDTO create(UserCreateRequestDTO dto) {

        if (userRepository.findByUsername(dto.username()).isPresent()) {
            throw new BusinessException("Username already exists");
        }

        Permission userPermission = permissionRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("Permission ROLE_USER not found"));

        User user = new User();
        user.setUsername(dto.username());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setFullName(dto.fullName());
        user.setCpf(dto.cpf());
        user.setEmail(dto.email());
        user.setCreaNumber(dto.creaNumber());

        user.getPermissions().add(userPermission);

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

        return new UserResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO update(Long id, UserUpdateRequestDTO dto) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setFullName(dto.fullName());
        user.setCpf(dto.cpf());
        user.setEmail(dto.email());
        user.setCreaNumber(dto.creaNumber());

        return new UserResponseDTO(user);
    }

    @Transactional
    public void updatePassword(String username, UserPasswordUpdateRequestDTO dto) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!passwordEncoder.matches(dto.currentPassword(), user.getPassword())) {
            throw new BusinessException("Current password is invalid");
        }

        user.setPassword(passwordEncoder.encode(dto.newPassword()));
    }

    @Transactional
    public void resetPassword(Long userId, String newPassword) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
    }

    @Transactional
    public void updateMyProfile(String username, UserUpdateRequestDTO dto) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setFullName(dto.fullName());
        user.setCpf(dto.cpf());
        user.setEmail(dto.email());
        user.setCreaNumber(dto.creaNumber());
    }

    @Transactional
    public void updateMyAvatar(String username, MultipartFile file) {

        if (file.isEmpty()) {
            throw new BusinessException("Avatar file is required");
        }

        if (!file.getContentType().startsWith("image/")) {
            throw new BusinessException("Invalid image type");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        try {
            user.setAvatar(file.getBytes());
            user.setAvatarContentType(file.getContentType());
        } catch (IOException e) {
            throw new BusinessException("Error processing avatar");
        }
    }

    @Transactional
    public void updatePermissions(Long userId, Set<String> permissionNames) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Set<Permission> permissions =
                new HashSet<>(permissionRepository.findByNameIn(permissionNames));

        if (permissions.size() != permissionNames.size()) {
            throw new BusinessException("One or more permissions are invalid");
        }

        user.setPermissions(permissions);
    }

    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found"));
        user.setIsActive(false);
    }

    @Transactional
    public void activate(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found"));
        user.setIsActive(true);
    }
}

