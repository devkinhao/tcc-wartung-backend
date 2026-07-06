package com.engenhariamaas.wartung.domain.customer.dto.request;

import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CustomerUpdateGeneralRequestDTO(String fantasyName,
                                              @NotBlank String legalName,
                                              @NotNull Boolean isCustomer,
                                              @NotNull AbvtexSealType abvtexSeal
                                 ) {
}
