package com.engenhariamaas.wartung.domain.config.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmailSettingsUpdateRequestDTO(
        @NotBlank @Size(max = 100) String host,
        @NotNull @Min(1) @Max(65535) Integer port,
        @NotBlank @Size(max = 100) String username,
        @Size(max = 100) String password,
        @NotBlank @Email @Size(max = 100) String fromAddress,
        @NotNull Boolean sendCopyToSender
) {
}
