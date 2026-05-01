package com.example.TestProject.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Имя обязательно")
        @Size(max = 120, message = "Имя не должно превышать 120 символов")
        String fullName,

        @NotBlank(message = "Email обязателен")
        @Email(message = "Некорректный формат email")
        String email,

        @NotBlank(message = "Пароль обязателен")
        @Size(min = 8, max = 120, message = "Пароль должен содержать от 8 до 120 символов")
        String password,

        @NotNull(message = "Роль обязательна")
        @Pattern(regexp = "STUDENT|INSTRUCTOR", message = "Доступна только регистрация студента или преподавателя")
        String role
) {
}
