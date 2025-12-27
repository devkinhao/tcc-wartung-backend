package com.engenhariamaas.inspection.domain.customer.dto.update;

import com.engenhariamaas.inspection.domain.customer.AbvtexSealType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CustomerUpdateGeneralDTO(String tradeName,
                                       @NotBlank String legalName,
                                       @NotNull Boolean isCustomer,
                                       @NotNull AbvtexSealType abvtexSeal
                                 ) {
}
