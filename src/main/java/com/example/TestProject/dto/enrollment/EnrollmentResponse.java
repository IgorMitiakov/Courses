package com.example.TestProject.dto.enrollment;

import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long id,
        Long courseId,
        String courseTitle,
        String categoryName,
        String instructorName,
        String status,
        Integer progressPercent,
        LocalDateTime enrolledAt
) {
}
