package com.engenhariamaas.wartung.domain.inspection.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Renovação de uma inspeção: cria uma nova inspeção herdando o cliente e o
 * serviço da inspeção de origem. Os demais campos ({@code notes}, {@code artNumber})
 * são exatamente os enviados — o formulário já os pré-preenche com os valores
 * anteriores quando faz sentido.
 */
public record InspectionRenewRequestDTO(@NotNull LocalDate inspectionDate,
                                        @NotNull LocalDate expirationDate,
                                        @Size(max = 255) String notes,
                                        @Pattern(
                                                regexp = "\\d{7,8}-\\d",
                                                message = "ART number must be in the format 0000000-0 or 00000000-0"
                                        )
                                        String artNumber) {
}
