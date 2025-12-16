package com.engenhariamaas.inspection.domain.customer.dto;

import com.engenhariamaas.inspection.domain.address.dto.AddressDTO;
import com.engenhariamaas.inspection.domain.customer.AbvtexSealType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CustomerRequestDTO(String tradeName,
                                 @NotBlank String legalName,
                                 @NotBlank @Pattern(regexp = "\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}") String cnpj,
                                 String phone,
                                 String mobilePhone,
                                 @Email String email,
                                 @NotNull AbvtexSealType abvtexSeal,
                                 @NotNull @Valid AddressDTO address
                                 ) {
}
