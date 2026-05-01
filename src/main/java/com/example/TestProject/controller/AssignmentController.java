package com.example.TestProject.controller;

import com.example.TestProject.dto.assignment.AssignmentRequest;
import com.example.TestProject.dto.assignment.AssignmentResponse;
import com.example.TestProject.security.AppUserPrincipal;
import com.example.TestProject.service.AssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lessons/{lessonId}/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse create(@PathVariable Long lessonId,
                                     @Valid @RequestBody AssignmentRequest request,
                                     @AuthenticationPrincipal AppUserPrincipal principal) {
        return assignmentService.createAssignment(lessonId, request, principal);
    }

    @PutMapping("/{assignmentId}")
    public AssignmentResponse update(@PathVariable Long lessonId,
                                     @PathVariable Long assignmentId,
                                     @Valid @RequestBody AssignmentRequest request,
                                     @AuthenticationPrincipal AppUserPrincipal principal) {
        return assignmentService.updateAssignment(lessonId, assignmentId, request, principal);
    }

    @DeleteMapping("/{assignmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long lessonId,
                       @PathVariable Long assignmentId,
                       @AuthenticationPrincipal AppUserPrincipal principal) {
        assignmentService.deleteAssignment(lessonId, assignmentId, principal);
    }
}
