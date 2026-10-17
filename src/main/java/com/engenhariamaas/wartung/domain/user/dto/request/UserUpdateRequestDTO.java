package com.engenhariamaas.wartung.domain.user.dto.request;

import jakarta.validation.constraints.*;

public record UserUpdateRequestDTO(@NotBlank @Size(max = 50) String fullName,
                                   @Pattern(
                                           regexp = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}",
                                           message = "CPF must be in the format XXX.XXX.XXX-XX"
                                   )
                                   String cpf,
                                   @Email @Size(max = 50) String email,
                                   @Size(max = 10) String creaNumber,
                                   @Size(max = 60) String profession
) {
}
