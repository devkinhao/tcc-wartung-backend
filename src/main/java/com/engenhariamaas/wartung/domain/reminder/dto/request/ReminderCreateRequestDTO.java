package com.engenhariamaas.wartung.domain.reminder.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReminderCreateRequestDTO(
        @NotBlank @Size(max = 500) String text,
        @NotNull @FutureOrPresent LocalDate dueDate,
        LocalTime dueTime,
        Long customerId,
        Long inspectionId
) {
}
