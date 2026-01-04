package com.engenhariamaas.inspection.domain.user.permission;

import com.engenhariamaas.inspection.domain.user.permission.dto.response.PermissionResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PermissionService {

    @Autowired
    private PermissionRepository permissionRepository;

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

