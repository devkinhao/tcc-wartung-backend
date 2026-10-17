package com.engenhariamaas.wartung.domain.user.permission;

import com.engenhariamaas.wartung.domain.user.permission.dto.response.PermissionResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;

    @Transactional(readOnly = true)
    public List<PermissionResponseDTO> findAll() {
        return permissionRepository.findAllByOrderByDescriptionAsc()
                .stream()
                .map(p -> new PermissionResponseDTO(
                        p.getId(),
                        p.getName(),
                        p.getDescription()
                ))
                .toList();
    }
}

