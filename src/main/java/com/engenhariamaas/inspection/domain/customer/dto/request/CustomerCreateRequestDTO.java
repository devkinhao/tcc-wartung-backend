package com.engenhariamaas.inspection.domain.customer.dto.request;

import com.engenhariamaas.inspection.domain.address.dto.request.AddressRequestDTO;
import com.engenhariamaas.inspection.domain.customer.enums.AbvtexSealType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CustomerCreateRequestDTO(String fantasyName,
                                       @NotBlank String legalName,
                                       @NotBlank
                                       @Pattern(
                                               regexp = "\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}",
                                               message = "CNPJ must be in the format XX.XXX.XXX/XXXX-XX"
                                       )
                                       String cnpj,
                                       String phone,
                                       String mobilePhone,
                                       @Email String email,
                                       @NotNull AbvtexSealType abvtexSeal,
                                       @NotNull @Valid AddressRequestDTO address
                                 ) {
}
