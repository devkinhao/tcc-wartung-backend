package com.engenhariamaas.inspection.controllers.auth.dto;

import java.util.Set;

public record LoginResponseDTO(String token, Set<String> permissions) {
}
