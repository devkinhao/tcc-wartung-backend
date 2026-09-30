package com.engenhariamaas.wartung.domain.inspection.dto.request;

import com.engenhariamaas.wartung.infra.util.StringUtils;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record InspectionCreateRequestDTO(@NotNull LocalDate inspectionDate,
                                         @NotNull LocalDate expirationDate,
                                         @Size(max = 255) String notes,
                                         @Pattern(
                                                 regexp = "\\d{7,8}-\\d",
                                                 message = "ART number must be in the format 0000000-0 or 00000000-0"
                                         )
                                         String artNumber,
                                         @NotNull Long serviceTypeId,
                                         @Size(max = 60) String manufacturer,
                                         @Size(max = 60) String model,
                                         @Size(max = 30) String capacity,
                                         @Positive Integer cylinderCount,
                                         @Positive Integer btu) {

    /**
     * Fabricante, modelo e observações são gravados sempre em caixa alta: são os
     * campos de texto livre da inspeção, e padronizá-los aqui evita o mesmo
     * equipamento cadastrado de formas diferentes ("Bosch", "bosch", "BOSCH").
     */
    public InspectionCreateRequestDTO {
        manufacturer = StringUtils.upperOrNull(manufacturer);
        model = StringUtils.upperOrNull(model);
        notes = StringUtils.upperOrNull(notes);
    }
}
