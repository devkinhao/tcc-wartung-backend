package com.engenhariamaas.wartung.domain.config.dto.response;

public record EmailSettingsResponseDTO(
        String host,
        Integer port,
        String username,
        String fromAddress,
        boolean hasPassword,
        boolean sendCopyToSender
) {
}
