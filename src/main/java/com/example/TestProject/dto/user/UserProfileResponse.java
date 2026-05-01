package com.example.TestProject.dto.user;

import com.example.TestProject.dto.enrollment.EnrollmentResponse;

import java.time.LocalDateTime;
import java.util.List;

public record UserProfileResponse(
        Long id,
        String fullName,
        String email,
        String role,
        LocalDateTime createdAt,
        List<EnrollmentResponse> enrollments
) {
}
