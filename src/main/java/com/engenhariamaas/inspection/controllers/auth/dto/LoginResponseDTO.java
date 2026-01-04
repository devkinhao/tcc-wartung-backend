package com.engenhariamaas.inspection.controllers.auth.dto;

import java.util.Set;

public record LoginResponseDTO(String token, String username, Set<String> permissions) {
}
