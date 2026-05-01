package com.example.TestProject.dto.course;

import com.example.TestProject.model.enums.CourseLevel;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CourseRequest(
        @NotBlank(message = "Название курса обязательно")
        @Size(max = 180, message = "Название курса не должно превышать 180 символов")
        String title,

        @NotBlank(message = "Краткое описание курса обязательно")
        @Size(max = 300, message = "Краткое описание курса не должно превышать 300 символов")
        String shortDescription,

        @NotBlank(message = "Полное описание курса обязательно")
        String description,

        @NotNull(message = "Уровень курса обязателен")
        CourseLevel level,

        @NotNull(message = "Длительность курса обязательна")
        @Min(value = 1, message = "Длительность курса должна быть больше 0")
        Integer durationHours,

        @NotNull(message = "Цена курса обязательна")
        @DecimalMin(value = "0.0", inclusive = true, message = "Цена курса не может быть отрицательной")
        BigDecimal price,

        @Size(max = 500, message = "Ссылка на обложку не должна превышать 500 символов")
        String thumbnailUrl,

        boolean published,

        @NotNull(message = "Категория курса обязательна")
        Long categoryId,

        @NotNull(message = "Преподаватель курса обязателен")
        Long instructorId
) {
}
