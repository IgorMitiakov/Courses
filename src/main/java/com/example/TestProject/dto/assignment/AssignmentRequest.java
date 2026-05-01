package com.example.TestProject.dto.assignment;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AssignmentRequest(
        @NotBlank(message = "Название задания обязательно")
        @Size(max = 180, message = "Название задания не должно превышать 180 символов")
        String title,

        @NotBlank(message = "Описание задания обязательно")
        String description,

        @FutureOrPresent(message = "Срок сдачи не может быть в прошлом")
        LocalDate dueDate,

        @NotNull(message = "Максимальный балл обязателен")
        @Min(value = 1, message = "Максимальный балл должен быть больше 0")
        @Max(value = 1000, message = "Максимальный балл слишком большой")
        Integer maxScore
) {
}
