package com.engenhariamaas.wartung.domain.customer.dto.request;

import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CustomerUpdateGeneralRequestDTO(String fantasyName,
                                              @NotBlank String legalName,
                                              @NotBlank
                                              @Pattern(
                                                      regexp = "\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}",
                                                      message = "CNPJ must be in the format XX.XXX.XXX/XXXX-XX"
                                              )
                                              String cnpj,
                                              @NotNull Boolean isCustomer,
                                              @NotNull AbvtexSealType abvtexSeal
                                 ) {
}
