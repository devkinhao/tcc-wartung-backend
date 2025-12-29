package com.engenhariamaas.inspection.domain.customer.dto.update;

import com.engenhariamaas.inspection.domain.customer.enums.AbvtexSealType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CustomerUpdateGeneralRequestDTO(String tradeName,
                                              @NotBlank String legalName,
                                              @NotNull Boolean isCustomer,
                                              @NotNull AbvtexSealType abvtexSeal
                                 ) {
}
