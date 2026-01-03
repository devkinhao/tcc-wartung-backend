package com.engenhariamaas.inspection.domain.user.dto.request;

import jakarta.validation.constraints.*;

public record UserCreateRequestDTO(@NotBlank @Size(min = 4, max = 50) String username,
                                   @NotBlank String password,
                                   String fullName,
                                   @Pattern(regexp = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}")String cpf,
                                   @Email String email,
                                   String creaNumber
                                   ) {
}
