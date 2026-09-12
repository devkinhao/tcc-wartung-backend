package com.engenhariamaas.wartung.domain.config.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * {@code password} é opcional: em branco/ausente mantém a senha atual (o GET
 * nunca retorna a senha, só {@code hasPassword}, então não há como reenviá-la).
 */
public record EmailSettingsUpdateRequestDTO(
        @NotBlank String host,
        @NotNull @Min(1) @Max(65535) Integer port,
        @NotBlank String username,
        String password,
        @NotBlank @Email String fromAddress,
        @NotNull Boolean sendCopyToSender
) {
}
