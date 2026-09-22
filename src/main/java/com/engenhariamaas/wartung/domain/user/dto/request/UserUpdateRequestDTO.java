package com.engenhariamaas.wartung.domain.user.dto.request;

import jakarta.validation.constraints.*;

public record UserUpdateRequestDTO(@NotBlank String fullName,
                                   @Pattern(
                                           regexp = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}",
                                           message = "CPF must be in the format XXX.XXX.XXX-XX"
                                   )
                                   String cpf,
                                   @Email String email,
                                   String creaNumber,
                                   String profession
) {
}
