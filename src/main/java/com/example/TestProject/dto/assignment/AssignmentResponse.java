package com.example.TestProject.dto.assignment;

import java.time.LocalDate;

public record AssignmentResponse(
        Long id,
        String title,
        String description,
        LocalDate dueDate,
        Integer maxScore
) {
}
