package com.engenhariamaas.wartung.domain.user.dto.request;

import jakarta.validation.constraints.*;

import java.util.Set;

public record UserCreateRequestDTO(@NotBlank
                                   @Size(min = 4, max = 50)
                                   @Pattern(
                                           regexp = "^[a-z0-9]+$",
                                           message = "Username must contain only lowercase letters and numbers"
                                   )
                                   String username,
                                   @NotBlank @PasswordSize String password,
                                   @NotBlank @Size(max = 50) String fullName,
                                   @Pattern(
                                           regexp = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}",
                                           message = "CPF must be in the format XXX.XXX.XXX-XX"
                                   )
                                   String cpf,
                                   @Email @Size(max = 50) String email,
                                   @Pattern(
                                           regexp = "\\(\\d{2}\\) \\d{5}-\\d{4}",
                                           message = "Mobile phone must be in the format (00) 00000-0000"
                                   )
                                   String mobilePhone,
                                   @Size(max = 10) String creaNumber,
                                   @Size(max = 60) String profession,
                                   Set<String> permissions
) {
}
