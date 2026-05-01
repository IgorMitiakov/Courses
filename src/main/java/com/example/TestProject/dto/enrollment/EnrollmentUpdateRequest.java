package com.example.TestProject.dto.enrollment;

import com.example.TestProject.model.enums.EnrollmentStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record EnrollmentUpdateRequest(
        @Min(value = 0, message = "Прогресс не может быть меньше 0")
        @Max(value = 100, message = "Прогресс не может быть больше 100")
        Integer progressPercent,
        EnrollmentStatus status
) {
}
