package com.example.TestProject.dto.course;

import com.example.TestProject.dto.category.CategoryResponse;
import com.example.TestProject.dto.user.UserSummaryResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CourseSummaryResponse(
        Long id,
        String title,
        String shortDescription,
        String description,
        String level,
        Integer durationHours,
        BigDecimal price,
        String thumbnailUrl,
        boolean published,
        LocalDateTime createdAt,
        CategoryResponse category,
        UserSummaryResponse instructor
) {
}
