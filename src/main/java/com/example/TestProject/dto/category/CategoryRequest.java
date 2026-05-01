package com.example.TestProject.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Название категории обязательно")
        @Size(max = 120, message = "Название категории не должно превышать 120 символов")
        String name,

        @Size(max = 600, message = "Описание категории не должно превышать 600 символов")
        String description,

        @NotBlank(message = "Slug обязателен")
        @Size(max = 120, message = "Slug не должен превышать 120 символов")
        String slug
) {
}
