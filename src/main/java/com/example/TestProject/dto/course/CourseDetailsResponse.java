package com.example.TestProject.dto.course;

import com.example.TestProject.dto.lesson.LessonResponse;

import java.util.List;

public record CourseDetailsResponse(
        CourseSummaryResponse course,
        List<LessonResponse> lessons
) {
}
