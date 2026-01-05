package com.engenhariamaas.inspection.domain.user.permission;

import com.engenhariamaas.inspection.domain.user.permission.dto.response.PermissionResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;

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

