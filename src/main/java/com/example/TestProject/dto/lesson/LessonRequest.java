package com.example.TestProject.dto.lesson;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LessonRequest(
        @NotBlank(message = "Название урока обязательно")
        @Size(max = 180, message = "Название урока не должно превышать 180 символов")
        String title,

        @Size(max = 300, message = "Краткое описание урока не должно превышать 300 символов")
        String summary,

        @NotBlank(message = "Контент урока обязателен")
        String content,

        @Size(max = 500, message = "Ссылка на видео не должна превышать 500 символов")
        String videoUrl,

        @NotNull(message = "Позиция урока обязательна")
        @Min(value = 1, message = "Позиция урока должна быть положительной")
        Integer position
) {
}
