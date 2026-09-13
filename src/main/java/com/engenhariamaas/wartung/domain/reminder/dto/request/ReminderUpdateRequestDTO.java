package com.engenhariamaas.wartung.domain.reminder.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

// Sem @FutureOrPresent aqui de propósito: editar o texto de um lembrete que já
// venceu (e continua pendente) não pode ser bloqueado só por causa da data antiga.
// A regra de "não retroativo" vale apenas na criação (ReminderCreateRequestDTO).
public record ReminderUpdateRequestDTO(
        @NotBlank @Size(max = 500) String text,
        @NotNull LocalDate dueDate,
        LocalTime dueTime
) {
}
