package com.example.TestProject.controller;

import com.example.TestProject.dto.enrollment.EnrollmentResponse;
import com.example.TestProject.dto.enrollment.EnrollmentUpdateRequest;
import com.example.TestProject.security.AppUserPrincipal;
import com.example.TestProject.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/api/courses/{courseId}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(@PathVariable Long courseId,
                                     @AuthenticationPrincipal AppUserPrincipal principal) {
        return enrollmentService.enroll(courseId, principal);
    }

    @GetMapping("/api/enrollments/me")
    public List<EnrollmentResponse> getMyEnrollments(@AuthenticationPrincipal AppUserPrincipal principal) {
        return enrollmentService.getMyEnrollments(principal);
    }

    @PatchMapping("/api/enrollments/{enrollmentId}")
    public EnrollmentResponse updateEnrollment(@PathVariable Long enrollmentId,
                                               @Valid @RequestBody EnrollmentUpdateRequest request,
                                               @AuthenticationPrincipal AppUserPrincipal principal) {
        return enrollmentService.updateEnrollment(enrollmentId, request, principal);
    }
}
