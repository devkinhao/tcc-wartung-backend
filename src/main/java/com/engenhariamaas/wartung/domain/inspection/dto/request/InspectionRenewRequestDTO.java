package com.engenhariamaas.wartung.domain.inspection.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Renovação de uma inspeção: cria uma nova inspeção herdando o cliente e o
 * serviço da inspeção de origem. Os demais campos ({@code notes}, {@code artNumber},
 * dados de equipamento) são exatamente os enviados — o formulário já os
 * pré-preenche com os valores anteriores quando faz sentido. A obrigatoriedade
 * dos campos de equipamento depende do serviço herdado — ver
 * {@code InspectionService#requireServiceFields}.
 */
public record InspectionRenewRequestDTO(@NotNull LocalDate inspectionDate,
                                        @NotNull LocalDate expirationDate,
                                        @Size(max = 255) String notes,
                                        @Pattern(
                                                regexp = "\\d{7,8}-\\d",
                                                message = "ART number must be in the format 0000000-0 or 00000000-0"
                                        )
                                        String artNumber,
                                        @Size(max = 60) String manufacturer,
                                        @Size(max = 60) String model,
                                        @Size(max = 30) String capacity,
                                        @Positive Integer cylinderCount,
                                        @Positive Integer btu) {
}
