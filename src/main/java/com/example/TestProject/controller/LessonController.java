package com.example.TestProject.controller;

import com.example.TestProject.dto.lesson.LessonRequest;
import com.example.TestProject.dto.lesson.LessonResponse;
import com.example.TestProject.security.AppUserPrincipal;
import com.example.TestProject.service.LessonService;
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
@RequestMapping("/api/courses/{courseId}/lessons")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LessonResponse create(@PathVariable Long courseId,
                                 @Valid @RequestBody LessonRequest request,
                                 @AuthenticationPrincipal AppUserPrincipal principal) {
        return lessonService.createLesson(courseId, request, principal);
    }

    @PutMapping("/{lessonId}")
    public LessonResponse update(@PathVariable Long courseId,
                                 @PathVariable Long lessonId,
                                 @Valid @RequestBody LessonRequest request,
                                 @AuthenticationPrincipal AppUserPrincipal principal) {
        return lessonService.updateLesson(courseId, lessonId, request, principal);
    }

    @DeleteMapping("/{lessonId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long courseId,
                       @PathVariable Long lessonId,
                       @AuthenticationPrincipal AppUserPrincipal principal) {
        lessonService.deleteLesson(courseId, lessonId, principal);
    }
}
