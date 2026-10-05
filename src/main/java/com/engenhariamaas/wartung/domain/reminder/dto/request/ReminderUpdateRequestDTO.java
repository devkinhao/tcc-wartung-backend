package com.engenhariamaas.wartung.domain.reminder.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

// Sem @FutureOrPresent de propósito: um lembrete vencido ainda pode ter o texto editado.
public record ReminderUpdateRequestDTO(
        @NotBlank @Size(max = 500) String text,
        @NotNull LocalDate dueDate,
        LocalTime dueTime
) {
}
