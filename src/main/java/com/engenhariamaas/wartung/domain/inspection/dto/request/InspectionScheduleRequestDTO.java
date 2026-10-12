package com.engenhariamaas.wartung.domain.inspection.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

/** O texto do lembrete vem pronto do frontend, no idioma de quem agendou. */
public record InspectionScheduleRequestDTO(
        @NotNull @FutureOrPresent LocalDate date,
        LocalTime time,
        @NotBlank @Size(max = 500) String reminderText
) {
}
