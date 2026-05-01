package com.example.TestProject.dto.lesson;

import com.example.TestProject.dto.assignment.AssignmentResponse;

import java.util.List;

public record LessonResponse(
        Long id,
        String title,
        String summary,
        String content,
        String videoUrl,
        Integer position,
        List<AssignmentResponse> assignments
) {
}
