package com.example.TestProject.controller;

import com.example.TestProject.dto.course.CourseDetailsResponse;
import com.example.TestProject.dto.course.CourseRequest;
import com.example.TestProject.dto.course.CourseSummaryResponse;
import com.example.TestProject.security.AppUserPrincipal;
import com.example.TestProject.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<CourseSummaryResponse> getAll(@RequestParam(required = false) Long categoryId,
                                              @RequestParam(required = false) String search) {
        return courseService.getPublishedCourses(categoryId, search);
    }

    @GetMapping("/manage")
    public List<CourseSummaryResponse> getAllForAdmin(@RequestParam(required = false) Long categoryId,
                                                      @RequestParam(required = false) String search,
                                                      @AuthenticationPrincipal AppUserPrincipal principal) {
        return courseService.getAllCoursesForAdmin(categoryId, search, principal);
    }

    @GetMapping("/{id}")
    public CourseDetailsResponse getById(@PathVariable Long id) {
        return courseService.getPublishedCourseDetails(id);
    }

    @GetMapping("/manage/{id}")
    public CourseDetailsResponse getByIdForAdmin(@PathVariable Long id,
                                                 @AuthenticationPrincipal AppUserPrincipal principal) {
        return courseService.getCourseDetailsForAdmin(id, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseSummaryResponse create(@Valid @RequestBody CourseRequest request,
                                        @AuthenticationPrincipal AppUserPrincipal principal) {
        return courseService.createCourse(request, principal);
    }

    @PutMapping("/{id}")
    public CourseSummaryResponse update(@PathVariable Long id,
                                        @Valid @RequestBody CourseRequest request,
                                        @AuthenticationPrincipal AppUserPrincipal principal) {
        return courseService.updateCourse(id, request, principal);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AppUserPrincipal principal) {
        courseService.deleteCourse(id, principal);
    }
}
