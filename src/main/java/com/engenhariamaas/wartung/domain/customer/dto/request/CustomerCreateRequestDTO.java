package com.engenhariamaas.wartung.domain.customer.dto.request;

import com.engenhariamaas.wartung.domain.address.dto.request.AddressRequestDTO;
import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;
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
                                       @Pattern(
                                               regexp = "\\(\\d{2}\\) \\d{4}-\\d{4}",
                                               message = "Phone must be in the format (00) 0000-0000"
                                       )
                                       String phone,
                                       @Pattern(
                                               regexp = "\\(\\d{2}\\) \\d{5}-\\d{4}",
                                               message = "Mobile phone must be in the format (00) 00000-0000"
                                       )
                                       String mobilePhone,
                                       @Email String email,
                                       @NotNull AbvtexSealType abvtexSeal,
                                       @NotNull @Valid AddressRequestDTO address
                                 ) {
}
